package com.quanta.ms.inv.application.impl;

import com.quanta.common.exception.exceptions.ApplicationException;
import com.quanta.domain.reference.enums.inv.InventoryPurposeTypeEnum;
import com.quanta.ms.inv.application.dto.in.command.IssueToProductionCommandInDto;
import com.quanta.ms.inv.application.dto.in.command.ReserveCommandInDto;
import com.quanta.ms.inv.application.dto.in.mrpreservation.*;
import com.quanta.ms.inv.application.dto.out.MrpReservationLineOutDto;
import com.quanta.ms.inv.application.port.interactor.IInvMrpReservationService;
import com.quanta.ms.inv.application.port.interactor.IInventoryLedgerTxService;
import com.quanta.ms.inv.application.port.output.IInvMrpReservationLineRepository;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvMrpReservationLine;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class InvMrpReservationService implements IInvMrpReservationService {

    private static final String ACTIVE = "active";
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    private final IInvMrpReservationLineRepository reservationLineRepository;
    private final IInventoryLedgerTxService inventoryLedgerTxService;

    @Override
    public Mono<List<MrpReservationLineOutDto>> upsertLines(UpsertMrpReservationLinesInDto in) {
        if (in == null) {
            return Mono.error(new ApplicationException("Body requerido",
                    ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
        }
        String refType = normRefType(in.refType());
        Integer refId = in.refId();
        if (in.lines() == null || in.lines().isEmpty()) {
            return Mono.error(new ApplicationException("lines requerido",
                    ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
        }

        return reservationLineRepository.findAllByRefTypeAndRefIdAndRecordState(refType, refId, ACTIVE)
                .flatMap(existing -> {
                    Map<String, BigDecimal> desired = toDesiredMap(in.lines());

                    if (!existing.isEmpty()) {
                        Map<String, BigDecimal> current = existing.stream()
                                .collect(Collectors.toMap(
                                        this::keyOf,
                                        e -> nz(e.getQtyReserved()),
                                        (a, b) -> a));
                        if (!current.equals(desired)) {
                            return Mono.error(new ApplicationException(
                                    "Reservas ya existen para " + refType + "#" + refId
                                            + ". Para cambiar asignación: release + volver a reservar + upsert.",
                                    ErrorInvEnum.ERROR_ALREADY_EXISTS.getCode(), HttpStatus.CONFLICT));
                        }
                        return Mono.just(toOut(existing));
                    }

                    List<InvMrpReservationLine> toSave = in.lines().stream()
                            .filter(Objects::nonNull)
                            .map(l -> InvMrpReservationLine.builder()
                                    .refType(refType)
                                    .refId(refId)
                                    .productId(l.productId())
                                    .warehouseId(l.warehouseId())
                                    .locationId(l.locationId())
                                    .qtyReserved(pos(l.quantity(), "quantity"))
                                    .qtyConsumed(ZERO)
                                    .qtyReleased(ZERO)
                                    .build())
                            .toList();

                    return Flux.fromIterable(toSave)
                            .concatMap(reservationLineRepository::save)
                            .collectList()
                            .map(this::toOut);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<List<MrpReservationLineOutDto>> getLines(MrpReservationKeyInDto key) {
        if (key == null) {
            return Mono.error(new ApplicationException("Body requerido",
                    ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
        }
        String refType = normRefType(key.refType());
        Integer refId = key.refId();
        return reservationLineRepository.findAllByRefTypeAndRefIdAndRecordState(refType, refId, ACTIVE)
                .map(this::toOut);
    }

    @Override
    public Mono<List<MrpReservationLineOutDto>> releaseOpen(ReleaseMrpReservationInDto in) {
        if (in == null) {
            return Mono.error(new ApplicationException("Body requerido",
                    ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
        }
        String refType = normRefType(in.refType());
        Integer refId = in.refId();
        String user = in.user();
        InventoryPurposeTypeEnum purpose = purposeByRefType(refType);
        String reference = refType + "#" + refId;

        return reservationLineRepository.findAllByRefTypeAndRefIdAndRecordState(refType, refId, ACTIVE)
                .flatMap(locked -> Flux.fromIterable(locked)
                        .concatMap(line -> {
                            BigDecimal open = open(line);
                            if (open.signum() <= 0) return Mono.just(line);

                            String purposeStr = (purpose == InventoryPurposeTypeEnum.PRODUCTION) ? "production" : "sales";
                            return inventoryLedgerTxService.unreserve(new ReserveCommandInDto(
                                            line.getProductId(), line.getWarehouseId(), line.getLocationId(),
                                            open, purposeStr, reference, user))
                                    .then(Mono.fromCallable(() -> {
                                        line.setQtyReleased(nz(line.getQtyReleased()).add(open));
                                        touch(line, user);
                                        return line;
                                    }));
                        })
                        .collectList()
                        .flatMap(updatedLines -> reservationLineRepository.saveAll(updatedLines))
                        .map(this::toOut));
    }

    @Override
    public Mono<List<MrpReservationLineOutDto>> consumeForProduction(ConsumeMrpReservationInDto in) {
        if (in == null) {
            return Mono.error(new ApplicationException("Body requerido",
                    ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
        }
        String refType = normRefType(in.refType());
        Integer refId = in.refId();
        String user = in.user();
        String reference = refType + "#" + refId;

        return reservationLineRepository.findAllByRefTypeAndRefIdAndRecordState(refType, refId, ACTIVE)
                .flatMap(locked -> {
                    if (locked.isEmpty()) {
                        return Mono.error(new ApplicationException(
                                "No hay reservas para consumir. " + reference,
                                ErrorInvEnum.ERROR_NOT_FOUND.getCode(), HttpStatus.NOT_FOUND));
                    }

                    Map<Integer, List<InvMrpReservationLine>> byProduct = locked.stream()
                            .collect(Collectors.groupingBy(InvMrpReservationLine::getProductId));

                    List<MrpReservationLineInDto> demands = (in.demands() == null) ? List.of() : in.demands();

                    return Flux.fromIterable(demands)
                            .concatMap(d -> {
                                Integer productId = d.productId();
                                BigDecimal demand = pos(d.quantity(), "quantity");

                                List<InvMrpReservationLine> candidates = new ArrayList<>(
                                        byProduct.getOrDefault(productId, List.of()));

                                if (d.warehouseId() != null) {
                                    candidates = candidates.stream()
                                            .filter(x -> Objects.equals(x.getWarehouseId(), d.warehouseId()))
                                            .collect(Collectors.toList());
                                }

                                candidates = candidates.stream()
                                        .sorted(Comparator.comparing(this::open).reversed()
                                                .thenComparing(InvMrpReservationLine::getWarehouseId)
                                                .thenComparing(InvMrpReservationLine::getLocationId))
                                        .collect(Collectors.toList());

                                // Process each candidate sequentially
                                final BigDecimal[] remaining = {demand};
                                return Flux.fromIterable(candidates)
                                        .concatMap(line -> {
                                            if (remaining[0].signum() <= 0) return Mono.empty();
                                            BigDecimal openQty = open(line);
                                            if (openQty.signum() <= 0) return Mono.empty();

                                            BigDecimal take = remaining[0].min(openQty).setScale(2, RoundingMode.HALF_UP);
                                            remaining[0] = remaining[0].subtract(take).setScale(2, RoundingMode.HALF_UP);

                                            return inventoryLedgerTxService.issueToProduction(new IssueToProductionCommandInDto(
                                                            line.getProductId(), line.getWarehouseId(), line.getLocationId(),
                                                            take, true, reference, null, user))
                                                    .then(Mono.fromCallable(() -> {
                                                        line.setQtyConsumed(nz(line.getQtyConsumed()).add(take));
                                                        touch(line, user);
                                                        return line;
                                                    }));
                                        })
                                        .then(Mono.defer(() -> {
                                            if (remaining[0].signum() > 0) {
                                                return Mono.error(new ApplicationException(
                                                        "Reserva insuficiente para productId=" + productId
                                                                + ". demand=" + demand + " missing=" + remaining[0] + " ref=" + reference,
                                                        ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                                            }
                                            return Mono.empty();
                                        }));
                            })
                            .then(reservationLineRepository.saveAll(locked))
                            .map(this::toOut);
                });
    }

    // -------------------------
    // Private helpers
    // -------------------------

    private String normRefType(String refType) {
        if (refType == null) throw new IllegalArgumentException("refType requerido");
        return refType.trim().toUpperCase(Locale.ROOT);
    }

    private InventoryPurposeTypeEnum purposeByRefType(String refType) {
        return switch (normRefType(refType)) {
            case "SALES_QUOTATION", "SALES_ORDER", "SALES_SHIPMENT" -> InventoryPurposeTypeEnum.SALES;
            case "PRODUCTION_TASK", "PRODUCTION_ORDER" -> InventoryPurposeTypeEnum.PRODUCTION;
            default -> throw new IllegalArgumentException("refType no soportado para reservas: " + refType);
        };
    }

    private List<MrpReservationLineOutDto> toOut(List<InvMrpReservationLine> rows) {
        return rows.stream()
                .sorted(Comparator.comparing(InvMrpReservationLine::getProductId)
                        .thenComparing(InvMrpReservationLine::getWarehouseId)
                        .thenComparing(InvMrpReservationLine::getLocationId))
                .map(r -> new MrpReservationLineOutDto(
                        r.getProductId(), r.getWarehouseId(), r.getLocationId(),
                        nz(r.getQtyReserved()), nz(r.getQtyConsumed()), nz(r.getQtyReleased()),
                        open(r)))
                .toList();
    }

    private Map<String, BigDecimal> toDesiredMap(List<MrpReservationLineInDto> lines) {
        return lines.stream()
                .collect(Collectors.toMap(
                        l -> keyOf(l.productId(), l.warehouseId(), l.locationId()),
                        l -> pos(l.quantity(), "quantity"),
                        BigDecimal::add));
    }

    private BigDecimal open(InvMrpReservationLine r) {
        return nz(r.getQtyReserved())
                .subtract(nz(r.getQtyConsumed()))
                .subtract(nz(r.getQtyReleased()))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal nz(BigDecimal v) {
        return v == null ? ZERO : v.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal pos(BigDecimal v, String name) {
        if (v == null) throw new IllegalArgumentException(name + " requerido");
        BigDecimal x = v.setScale(2, RoundingMode.HALF_UP);
        if (x.signum() <= 0) throw new IllegalArgumentException(name + " debe ser > 0");
        return x;
    }

    private void touch(InvMrpReservationLine r, String user) {
        r.setLastUpdate(LocalDateTime.now());
        r.setLastModifiedBy(user);
    }

    private String keyOf(InvMrpReservationLine e) {
        return keyOf(e.getProductId(), e.getWarehouseId(), e.getLocationId());
    }

    private String keyOf(Integer productId, Integer warehouseId, Integer locationId) {
        return productId + "|" + warehouseId + "|" + locationId;
    }
}
