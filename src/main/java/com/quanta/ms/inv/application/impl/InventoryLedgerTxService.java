package com.quanta.ms.inv.application.impl;

import com.quanta.common.exception.exceptions.ApplicationException;
import com.quanta.domain.reference.enums.common.CommonRecordStateEnum;
import com.quanta.domain.reference.enums.inv.InvInventoryMoveTypeEnum;
import com.quanta.domain.reference.enums.inv.InvPutAwayRefTypeEnum;
import com.quanta.domain.reference.enums.inv.InvPutAwayStatusEnum;
import com.quanta.domain.reference.enums.inv.InventoryMovementTypeEnum;
import com.quanta.domain.reference.enums.inv.InventoryPurposeTypeEnum;
import com.quanta.ms.inv.application.dto.in.FindAvailablePositionsInDto;
import com.quanta.ms.inv.application.dto.in.InventoryLineDto;
import com.quanta.ms.inv.application.dto.in.InventoryTraceInfoDto;
import com.quanta.ms.inv.application.dto.in.command.*;
import com.quanta.ms.inv.application.dto.in.putaway.*;
import com.quanta.ms.inv.application.dto.out.AllocationResult;
import com.quanta.ms.inv.application.dto.out.InvInventoryAvailablePositionOutDto;
import com.quanta.ms.inv.application.dto.out.InventoryLineOutDto;
import com.quanta.ms.inv.application.dto.out.InventoryMissingLineOutDto;
import com.quanta.ms.inv.application.port.interactor.IInventoryLedgerTxService;
import com.quanta.ms.inv.application.port.output.*;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class InventoryLedgerTxService implements IInventoryLedgerTxService {

    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    private static final String ACTIVE = CommonRecordStateEnum.ACTIVE.getValue();

    private final IInvInventoryRepository invInventoryRepository;
    private final IInvInventoryMovementRepository invInventoryMovementRepository;
    private final IInvProductRepository invProductRepository;
    private final IInvPutAwayDocRepository putawayDocRepository;
    private final IInvPutAwayLineRepository putawayLineRepository;

    // -------------------------
    // Compras / Tránsito
    // -------------------------

    @Override
    public Mono<Void> increaseInTransitFromPO(PoTransitCommandInDto dto) {
        BigDecimal q = pos(dto.quantity(), "qty");
        return getOrCreateInv(dto.productId(), dto.warehouseId(), dto.locationId())
                .flatMap(inv -> getProductForUpdate(dto.productId())
                        .flatMap(p -> saveMovement(inv.getId(), InventoryMovementTypeEnum.PO_IN_TRANSIT, q, dto.reference(), null, null, dto.user())
                                .then(Mono.fromCallable(() -> {
                                    inv.setInTransit(nz(inv.getInTransit()).add(q));
                                    touch(inv, dto.user());
                                    return inv;
                                }))
                                .flatMap(invInventoryRepository::save)
                                .flatMap(saved -> {
                                    applyProductDelta(p, ZERO, ZERO, q, ZERO);
                                    touch(p, dto.user());
                                    return invProductRepository.save(p);
                                })))
                .then();
    }

    @Override
    public Mono<Void> decreaseInTransitFromPO(PoTransitCommandInDto dto) {
        BigDecimal q = pos(dto.quantity(), "qty");
        return getOrCreateInv(dto.productId(), dto.warehouseId(), dto.locationId())
                .flatMap(inv -> {
                    BigDecimal t = nz(inv.getInTransit());
                    if (t.compareTo(q) < 0) {
                        return Mono.error(new ApplicationException(
                                "Cancel tránsito excede in_transit. transit=" + t + " cancel=" + q,
                                ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                    }
                    return getProductForUpdate(dto.productId())
                            .flatMap(p -> saveMovement(inv.getId(), InventoryMovementTypeEnum.PO_TRANSIT_CANCEL, q, dto.reference(), null, null, dto.user())
                                    .then(Mono.fromCallable(() -> {
                                        inv.setInTransit(t.subtract(q));
                                        touch(inv, dto.user());
                                        return inv;
                                    }))
                                    .flatMap(invInventoryRepository::save)
                                    .flatMap(saved -> {
                                        applyProductDelta(p, ZERO, ZERO, q.negate(), ZERO);
                                        touch(p, dto.user());
                                        return invProductRepository.save(p);
                                    }));
                })
                .then();
    }

    @Override
    public Mono<Void> receivePurchase(ReceivePurchaseCommandInDto dto) {
        BigDecimal q = pos(dto.quantity(), "qty");
        return getOrCreateInv(dto.productId(), dto.warehouseId(), dto.locationId())
                .flatMap(inv -> {
                    BigDecimal t = nz(inv.getInTransit());
                    if (t.compareTo(q) < 0) {
                        return Mono.error(new ApplicationException(
                                "Recepción excede tránsito. transit=" + t + " receive=" + q,
                                ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                    }
                    return getProductForUpdate(dto.productId())
                            .flatMap(p -> saveMovement(inv.getId(), InventoryMovementTypeEnum.RECEIPT_PO, q, dto.reference(), null, dto.traceInfo(), dto.user())
                                    .then(Mono.fromCallable(() -> {
                                        inv.setInTransit(t.subtract(q));
                                        inv.setQuantity(nz(inv.getQuantity()).add(q));
                                        touch(inv, dto.user());
                                        return inv;
                                    }))
                                    .flatMap(invInventoryRepository::save)
                                    .flatMap(saved -> {
                                        applyProductDelta(p, q, ZERO, q.negate(), q);
                                        touch(p, dto.user());
                                        return invProductRepository.save(p);
                                    }));
                })
                .then();
    }

    // -------------------------
    // Reservas
    // -------------------------

    @Override
    public Mono<Void> reserve(ReserveCommandInDto dto) {
        BigDecimal q = pos(dto.quantity(), "qty");
        InventoryPurposeTypeEnum purposeType = resolvedPurpose(dto.purposeType());
        return getOrCreateInv(dto.productId(), dto.warehouseId(), dto.locationId())
                .flatMap(inv -> {
                    BigDecimal available = nz(inv.getQuantity()).subtract(nz(inv.getReserved()));
                    if (available.compareTo(q) < 0) {
                        return Mono.error(new ApplicationException(
                                "Reserva excede disponible. available=" + available + " reserve=" + q,
                                ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                    }
                    InventoryMovementTypeEnum mt = (purposeType == InventoryPurposeTypeEnum.PRODUCTION)
                            ? InventoryMovementTypeEnum.RESERVE_PROD
                            : InventoryMovementTypeEnum.RESERVE_SALES;
                    return getProductForUpdate(dto.productId())
                            .flatMap(p -> saveMovement(inv.getId(), mt, q, dto.reference(), null, null, dto.user())
                                    .then(Mono.fromCallable(() -> {
                                        inv.setReserved(nz(inv.getReserved()).add(q));
                                        touch(inv, dto.user());
                                        return inv;
                                    }))
                                    .flatMap(invInventoryRepository::save)
                                    .flatMap(saved -> {
                                        applyProductDelta(p, ZERO, q, ZERO, q.negate());
                                        touch(p, dto.user());
                                        return invProductRepository.save(p);
                                    }));
                })
                .then();
    }

    @Override
    public Mono<Void> unreserve(ReserveCommandInDto dto) {
        BigDecimal q = pos(dto.quantity(), "qty");
        InventoryPurposeTypeEnum purposeType = resolvedPurpose(dto.purposeType());
        return getOrCreateInv(dto.productId(), dto.warehouseId(), dto.locationId())
                .flatMap(inv -> {
                    BigDecimal r = nz(inv.getReserved());
                    if (r.compareTo(q) < 0) {
                        return Mono.error(new ApplicationException(
                                "Unreserve excede reserved. reserved=" + r + " unreserve=" + q,
                                ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                    }
                    InventoryMovementTypeEnum mt = (purposeType == InventoryPurposeTypeEnum.PRODUCTION)
                            ? InventoryMovementTypeEnum.UNRESERVE_PROD
                            : InventoryMovementTypeEnum.UNRESERVE_SALES;
                    return getProductForUpdate(dto.productId())
                            .flatMap(p -> saveMovement(inv.getId(), mt, q, dto.reference(), null, null, dto.user())
                                    .then(Mono.fromCallable(() -> {
                                        inv.setReserved(r.subtract(q));
                                        touch(inv, dto.user());
                                        return inv;
                                    }))
                                    .flatMap(invInventoryRepository::save)
                                    .flatMap(saved -> {
                                        applyProductDelta(p, ZERO, q.negate(), ZERO, q);
                                        touch(p, dto.user());
                                        return invProductRepository.save(p);
                                    }));
                })
                .then();
    }

    @Override
    public Mono<BigDecimal> reserveUpTo(ReserveUpToCommandInDto dto) {
        BigDecimal req = pos(dto.requested(), "requested");
        InventoryPurposeTypeEnum purposeType = resolvedPurpose(dto.purposeType());
        return getOrCreateInv(dto.productId(), dto.warehouseId(), dto.locationId())
                .flatMap(inv -> {
                    BigDecimal available = nz(inv.getQuantity()).subtract(nz(inv.getReserved()));
                    BigDecimal toReserve = available.min(req);
                    if (toReserve.compareTo(ZERO) == 0) return Mono.just(ZERO);

                    InventoryMovementTypeEnum mt = (purposeType == InventoryPurposeTypeEnum.PRODUCTION)
                            ? InventoryMovementTypeEnum.RESERVE_PROD
                            : InventoryMovementTypeEnum.RESERVE_SALES;

                    return getProductForUpdate(dto.productId())
                            .flatMap(p -> saveMovement(inv.getId(), mt, toReserve, dto.reference(), null, null, dto.user())
                                    .then(Mono.fromCallable(() -> {
                                        inv.setReserved(nz(inv.getReserved()).add(toReserve));
                                        touch(inv, dto.user());
                                        return inv;
                                    }))
                                    .flatMap(invInventoryRepository::save)
                                    .flatMap(saved -> {
                                        applyProductDelta(p, ZERO, toReserve, ZERO, toReserve.negate());
                                        touch(p, dto.user());
                                        return invProductRepository.save(p);
                                    })
                                    .thenReturn(toReserve));
                });
    }

    @Override
    public Mono<Void> reserveBatch(ReserveBatchCommandInDto dto) {
        if (dto.lines() == null) return Mono.empty();
        List<InventoryLineDto> ordered = dto.lines().stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(InventoryLineDto::productId)
                        .thenComparing(InventoryLineDto::warehouseId)
                        .thenComparing(InventoryLineDto::locationId))
                .toList();
        return Flux.fromIterable(ordered)
                .concatMap(l -> reserve(new ReserveCommandInDto(
                        l.productId(), l.warehouseId(), l.locationId(), l.quantity(),
                        dto.purposeType(), dto.reference(), dto.user())))
                .then();
    }

    // -------------------------
    // Producción
    // -------------------------

    @Override
    public Mono<Void> issueToProduction(IssueToProductionCommandInDto dto) {
        BigDecimal q = pos(dto.quantity(), "qty");
        return getOrCreateInv(dto.productId(), dto.warehouseId(), dto.locationId())
                .flatMap(inv -> {
                    BigDecimal invQty = nz(inv.getQuantity());
                    BigDecimal invRes = nz(inv.getReserved());

                    if (invQty.compareTo(q) < 0) {
                        return Mono.error(new ApplicationException(
                                "Issue excede quantity. quantity=" + invQty + " issue=" + q,
                                ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                    }

                    if (dto.consumeFromReserved()) {
                        if (invRes.compareTo(q) < 0) {
                            return Mono.error(new ApplicationException(
                                    "Issue excede reserved. reserved=" + invRes + " issue=" + q,
                                    ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                        }
                        inv.setReserved(invRes.subtract(q));
                    } else {
                        BigDecimal available = invQty.subtract(invRes);
                        if (available.compareTo(q) < 0) {
                            return Mono.error(new ApplicationException(
                                    "Issue sin reserva excede disponible. available=" + available + " issue=" + q,
                                    ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                        }
                    }

                    return getProductForUpdate(dto.productId())
                            .flatMap(p -> saveMovement(inv.getId(), InventoryMovementTypeEnum.ISSUE_PROD, q, dto.reference(), null, dto.traceInfo(), dto.user())
                                    .then(Mono.fromCallable(() -> {
                                        inv.setQuantity(invQty.subtract(q));
                                        touch(inv, dto.user());
                                        return inv;
                                    }))
                                    .flatMap(invInventoryRepository::save)
                                    .flatMap(saved -> {
                                        BigDecimal deltaCommitted = dto.consumeFromReserved() ? q.negate() : ZERO;
                                        BigDecimal deltaAvailable = dto.consumeFromReserved() ? ZERO : q.negate();
                                        applyProductDelta(p, q.negate(), deltaCommitted, ZERO, deltaAvailable);
                                        touch(p, dto.user());
                                        return invProductRepository.save(p);
                                    }));
                })
                .then();
    }

    @Override
    public Mono<Void> issueBatchToProduction(IssueBatchToProductionBatchCommandInDto dto) {
        if (dto.lines() == null) return Mono.empty();
        List<InventoryLineDto> ordered = dto.lines().stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(InventoryLineDto::productId)
                        .thenComparing(InventoryLineDto::warehouseId)
                        .thenComparing(InventoryLineDto::locationId))
                .toList();
        return Flux.fromIterable(ordered)
                .concatMap(l -> issueToProduction(new IssueToProductionCommandInDto(
                        l.productId(), l.warehouseId(), l.locationId(), l.quantity(),
                        dto.consumeFromReserved(), dto.reference(), null, dto.user())))
                .then();
    }

    @Override
    public Mono<Void> returnFromProduction(ReturnFromProductionCommandInDto dto) {
        BigDecimal q = pos(dto.quantity(), "qty");
        return getOrCreateInv(dto.productId(), dto.warehouseId(), dto.locationId())
                .flatMap(inv -> getProductForUpdate(dto.productId())
                        .flatMap(p -> saveMovement(inv.getId(), InventoryMovementTypeEnum.RETURN_FROM_PROD, q, dto.reference(), null, dto.traceInfo(), dto.user())
                                .then(Mono.fromCallable(() -> {
                                    inv.setQuantity(nz(inv.getQuantity()).add(q));
                                    touch(inv, dto.user());
                                    return inv;
                                }))
                                .flatMap(invInventoryRepository::save)
                                .flatMap(saved -> {
                                    applyProductDelta(p, q, ZERO, ZERO, q);
                                    touch(p, dto.user());
                                    return invProductRepository.save(p);
                                })))
                .then();
    }

    @Override
    public Mono<Void> scrap(ScrapCommandInDto dto) {
        BigDecimal q = pos(dto.quantity(), "qty");
        return getOrCreateInv(dto.productId(), dto.warehouseId(), dto.locationId())
                .flatMap(inv -> {
                    BigDecimal invQty = nz(inv.getQuantity());
                    BigDecimal invRes = nz(inv.getReserved());

                    if (invQty.compareTo(q) < 0) {
                        return Mono.error(new ApplicationException("Scrap excede quantity.",
                                ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                    }
                    if (dto.consumeFromReserved()) {
                        if (invRes.compareTo(q) < 0) {
                            return Mono.error(new ApplicationException("Scrap excede reserved.",
                                    ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                        }
                        inv.setReserved(invRes.subtract(q));
                    } else {
                        BigDecimal available = invQty.subtract(invRes);
                        if (available.compareTo(q) < 0) {
                            return Mono.error(new ApplicationException("Scrap sin reserva excede disponible.",
                                    ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                        }
                    }

                    return getProductForUpdate(dto.productId())
                            .flatMap(p -> saveMovement(inv.getId(), InventoryMovementTypeEnum.SCRAP, q, dto.reference(), null, null, dto.user())
                                    .then(Mono.fromCallable(() -> {
                                        inv.setQuantity(invQty.subtract(q));
                                        touch(inv, dto.user());
                                        return inv;
                                    }))
                                    .flatMap(invInventoryRepository::save)
                                    .flatMap(saved -> {
                                        BigDecimal deltaCommitted = dto.consumeFromReserved() ? q.negate() : ZERO;
                                        BigDecimal deltaAvailable = dto.consumeFromReserved() ? ZERO : q.negate();
                                        applyProductDelta(p, q.negate(), deltaCommitted, ZERO, deltaAvailable);
                                        touch(p, dto.user());
                                        return invProductRepository.save(p);
                                    }));
                })
                .then();
    }

    @Override
    public Mono<Void> receiveProduction(ReceiveProductionCommandInDto dto) {
        BigDecimal q = pos(dto.quantity(), "qty");
        return getOrCreateInv(dto.productId(), dto.warehouseId(), dto.locationId())
                .flatMap(inv -> getProductForUpdate(dto.productId())
                        .flatMap(p -> saveMovement(inv.getId(), InventoryMovementTypeEnum.RECEIPT_PROD, q, dto.reference(), null, null, dto.user())
                                .then(Mono.fromCallable(() -> {
                                    inv.setQuantity(nz(inv.getQuantity()).add(q));
                                    touch(inv, dto.user());
                                    return inv;
                                }))
                                .flatMap(invInventoryRepository::save)
                                .flatMap(saved -> {
                                    BigDecimal deltaCommitted = dto.makeToOrder() ? q : ZERO;
                                    BigDecimal deltaAvailable = dto.makeToOrder() ? ZERO : q;
                                    applyProductDelta(p, q, deltaCommitted, ZERO, deltaAvailable);
                                    touch(p, dto.user());
                                    return invProductRepository.save(p);
                                })))
                .then();
    }

    // -------------------------
    // Ventas / Logística
    // -------------------------

    @Override
    public Mono<Void> shipToCustomer(ShipToCustomerCommandInDto dto) {
        BigDecimal q = pos(dto.quantity(), "qty");
        return getOrCreateInv(dto.productId(), dto.warehouseId(), dto.locationId())
                .flatMap(inv -> {
                    BigDecimal invQty = nz(inv.getQuantity());
                    BigDecimal invRes = nz(inv.getReserved());

                    if (invQty.compareTo(q) < 0) {
                        return Mono.error(new ApplicationException("Ship excede quantity.",
                                ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                    }
                    if (dto.consumeFromReserved()) {
                        if (invRes.compareTo(q) < 0) {
                            return Mono.error(new ApplicationException("Ship excede reserved.",
                                    ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                        }
                        inv.setReserved(invRes.subtract(q));
                    } else {
                        BigDecimal available = invQty.subtract(invRes);
                        if (available.compareTo(q) < 0) {
                            return Mono.error(new ApplicationException("Ship sin reserva excede disponible.",
                                    ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                        }
                    }

                    return getProductForUpdate(dto.productId())
                            .flatMap(p -> saveMovement(inv.getId(), InventoryMovementTypeEnum.SHIP_SALES, q, dto.reference(), null, dto.traceInfo(), dto.user())
                                    .then(Mono.fromCallable(() -> {
                                        inv.setQuantity(invQty.subtract(q));
                                        if (dto.trackInTransitByLocation()) {
                                            inv.setInTransit(nz(inv.getInTransit()).add(q));
                                        }
                                        touch(inv, dto.user());
                                        return inv;
                                    }))
                                    .flatMap(invInventoryRepository::save)
                                    .flatMap(saved -> {
                                        BigDecimal deltaCommitted = dto.consumeFromReserved() ? q.negate() : ZERO;
                                        BigDecimal deltaAvailable = dto.consumeFromReserved() ? ZERO : q.negate();
                                        applyProductDelta(p, q.negate(), deltaCommitted, q, deltaAvailable);
                                        touch(p, dto.user());
                                        return invProductRepository.save(p);
                                    }));
                })
                .then();
    }

    @Override
    public Mono<Void> confirmDelivery(ConfirmDeliveryCommandInDto dto) {
        BigDecimal q = pos(dto.quantity(), "qty");
        return getProductForUpdate(dto.productId())
                .flatMap(p -> {
                    BigDecimal transitP = nz(p.getInTransitQuantity());
                    if (transitP.compareTo(q) < 0) {
                        return Mono.error(new ApplicationException("Deliver excede in_transit del producto.",
                                ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                    }

                    Mono<Integer> invIdMono;
                    if (dto.trackInTransitByLocation()) {
                        invIdMono = getOrCreateInv(dto.productId(), dto.warehouseIdIfTracking(), dto.locationIdIfTracking())
                                .flatMap(inv -> {
                                    BigDecimal transitInv = nz(inv.getInTransit());
                                    if (transitInv.compareTo(q) < 0) {
                                        return Mono.error(new ApplicationException("Deliver excede in_transit de ubicación.",
                                                ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                                    }
                                    inv.setInTransit(transitInv.subtract(q));
                                    touch(inv, dto.user());
                                    return invInventoryRepository.save(inv).map(InvInventory::getId);
                                });
                    } else {
                        invIdMono = Mono.just((Integer) null);
                    }

                    return invIdMono.flatMap(invId ->
                            saveMovement(invId, InventoryMovementTypeEnum.DELIVER_SALES, q, dto.reference(), null, null, dto.user())
                                    .then(Mono.fromCallable(() -> {
                                        applyProductDelta(p, ZERO, ZERO, q.negate(), ZERO);
                                        touch(p, dto.user());
                                        return p;
                                    }))
                                    .flatMap(invProductRepository::save));
                })
                .then();
    }

    @Override
    public Mono<Void> cancelShipment(CancelShipmentCommandInDto dto) {
        BigDecimal q = pos(dto.quantity(), "qty");
        return getOrCreateInv(dto.productId(), dto.warehouseId(), dto.locationId())
                .flatMap(inv -> {
                    if (dto.trackInTransitByLocation()) {
                        BigDecimal t = nz(inv.getInTransit());
                        if (t.compareTo(q) < 0) {
                            return Mono.error(new ApplicationException("Cancel shipment excede tránsito en ubicación.",
                                    ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                        }
                        inv.setInTransit(t.subtract(q));
                    }
                    return getProductForUpdate(dto.productId())
                            .flatMap(p -> Mono.fromCallable(() -> {
                                        inv.setQuantity(nz(inv.getQuantity()).add(q));
                                        touch(inv, dto.user());
                                        return inv;
                                    })
                                    .flatMap(invInventoryRepository::save)
                                    .flatMap(saved -> {
                                        applyProductDelta(p, q, ZERO, q.negate(), q);
                                        touch(p, dto.user());
                                        return invProductRepository.save(p);
                                    }));
                })
                .then();
    }

    @Override
    public Mono<Void> returnFromCustomer(ReturnFromCustomerCommandInDto dto) {
        BigDecimal q = pos(dto.quantity(), "qty");
        return getOrCreateInv(dto.productId(), dto.warehouseId(), dto.locationId())
                .flatMap(inv -> getProductForUpdate(dto.productId())
                        .flatMap(p -> saveMovement(inv.getId(), InventoryMovementTypeEnum.RETURN_FROM_CUSTOMER, q, dto.reference(), null, dto.traceInfo(), dto.user())
                                .then(Mono.fromCallable(() -> {
                                    inv.setQuantity(nz(inv.getQuantity()).add(q));
                                    touch(inv, dto.user());
                                    return inv;
                                }))
                                .flatMap(invInventoryRepository::save)
                                .flatMap(saved -> {
                                    applyProductDelta(p, q, ZERO, ZERO, q);
                                    touch(p, dto.user());
                                    return invProductRepository.save(p);
                                })))
                .then();
    }

    // -------------------------
    // Transferencias / Ajustes
    // -------------------------

    @Override
    public Mono<Void> transfer(TransferCommandInDto dto) {
        BigDecimal q = pos(dto.quantity(), "qty");
        return getOrCreateInv(dto.productId(), dto.fromWarehouseId(), dto.fromLocationId())
                .flatMap(from -> getOrCreateInv(dto.productId(), dto.toWarehouseId(), dto.toLocationId())
                        .flatMap(to -> {
                            BigDecimal availableFrom = nz(from.getQuantity()).subtract(nz(from.getReserved()));
                            if (availableFrom.compareTo(q) < 0) {
                                return Mono.error(new ApplicationException("Transfer excede disponible en origen.",
                                        ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                            }
                            return saveMovement(from.getId(), InventoryMovementTypeEnum.TRANSFER_OUT, q, dto.reference(), dto.toWarehouseId(), dto.traceInfo(), dto.user())
                                    .then(saveMovement(to.getId(), InventoryMovementTypeEnum.TRANSFER_IN, q, dto.reference(), null, dto.traceInfo(), dto.user()))
                                    .then(Mono.fromCallable(() -> {
                                        from.setQuantity(nz(from.getQuantity()).subtract(q));
                                        touch(from, dto.user());
                                        return from;
                                    }))
                                    .flatMap(invInventoryRepository::save)
                                    .flatMap(saved -> {
                                        to.setQuantity(nz(to.getQuantity()).add(q));
                                        touch(to, dto.user());
                                        return invInventoryRepository.save(to);
                                    });
                        }))
                .then();
    }

    @Override
    public Mono<Void> adjust(AdjustCommandInDto dto) {
        if (dto.deltaQty() == null) {
            return Mono.error(new ApplicationException("deltaQty es requerido",
                    ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
        }
        BigDecimal d = scale(dto.deltaQty());
        if (d.compareTo(ZERO) == 0) {
            return Mono.error(new ApplicationException("deltaQty != 0",
                    ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
        }
        return getOrCreateInv(dto.productId(), dto.warehouseId(), dto.locationId())
                .flatMap(inv -> {
                    BigDecimal invQty = nz(inv.getQuantity());
                    BigDecimal invRes = nz(inv.getReserved());
                    if (d.signum() < 0) {
                        BigDecimal available = invQty.subtract(invRes);
                        if (available.compareTo(d.abs()) < 0) {
                            return Mono.error(new ApplicationException("Ajuste negativo excede disponible.",
                                    ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                        }
                    }
                    BigDecimal newQty = invQty.add(d);
                    if (newQty.compareTo(ZERO) < 0) {
                        return Mono.error(new ApplicationException("Ajuste deja quantity negativa.",
                                ErrorInvEnum.ERROR_NEGATIVE_QUANTITY.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                    }
                    return getProductForUpdate(dto.productId())
                            .flatMap(p -> saveMovement(inv.getId(), InventoryMovementTypeEnum.ADJUSTMENT, d.abs(), dto.reason(), null, dto.traceInfo(), dto.user())
                                    .then(Mono.fromCallable(() -> {
                                        inv.setQuantity(newQty);
                                        touch(inv, dto.user());
                                        return inv;
                                    }))
                                    .flatMap(invInventoryRepository::save)
                                    .flatMap(saved -> {
                                        applyProductDelta(p, d, ZERO, ZERO, d);
                                        touch(p, dto.user());
                                        return invProductRepository.save(p);
                                    }));
                })
                .then();
    }

    @Override
    public Mono<Void> adjustInTransit(AdjustInTransitCommandInDto dto) {
        if (dto.deltaQty() == null) {
            return Mono.error(new ApplicationException("deltaQty es requerido",
                    ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
        }
        BigDecimal d = scale(dto.deltaQty());
        if (d.compareTo(ZERO) == 0) {
            return Mono.error(new ApplicationException("deltaQty != 0",
                    ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
        }
        return getOrCreateInv(dto.productId(), dto.warehouseId(), dto.locationId())
                .flatMap(inv -> {
                    BigDecimal currentTransit = nz(inv.getInTransit());
                    if (d.signum() < 0) {
                        BigDecimal abs = d.abs();
                        if (currentTransit.compareTo(abs) < 0) {
                            return Mono.error(new ApplicationException(
                                    "Ajuste tránsito negativo excede in_transit. transit=" + currentTransit + " delta=" + d,
                                    ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                        }
                    }
                    InventoryMovementTypeEnum mt = (d.signum() > 0)
                            ? InventoryMovementTypeEnum.PO_IN_TRANSIT
                            : InventoryMovementTypeEnum.PO_TRANSIT_CANCEL;
                    BigDecimal newTransit = currentTransit.add(d);
                    if (newTransit.compareTo(ZERO) < 0) {
                        return Mono.error(new ApplicationException("Ajuste deja in_transit negativo. in_transit=" + newTransit,
                                ErrorInvEnum.ERROR_NEGATIVE_QUANTITY.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                    }
                    return getProductForUpdate(dto.productId())
                            .flatMap(p -> saveMovement(inv.getId(), mt, d.abs(), dto.reference(), null, null, dto.user())
                                    .then(Mono.fromCallable(() -> {
                                        inv.setInTransit(newTransit);
                                        touch(inv, dto.user());
                                        return inv;
                                    }))
                                    .flatMap(invInventoryRepository::save)
                                    .flatMap(saved -> {
                                        applyProductDelta(p, ZERO, ZERO, d, ZERO);
                                        touch(p, dto.user());
                                        return invProductRepository.save(p);
                                    }));
                })
                .then();
    }

    @Override
    public Mono<Void> rebuildProductAggregates(RebuildProductAggregatesCommandInDto dto) {
        return getProductForUpdate(dto.productId())
                .flatMap(p -> invInventoryRepository.findAllByProductIdAndRecordState(dto.productId(), ACTIVE)
                        .flatMap(rows -> {
                            BigDecimal sumQty = ZERO;
                            BigDecimal sumReserved = ZERO;
                            BigDecimal sumTransit = ZERO;
                            for (InvInventory i : rows) {
                                sumQty = sumQty.add(nz(i.getQuantity()));
                                sumReserved = sumReserved.add(nz(i.getReserved()));
                                sumTransit = sumTransit.add(nz(i.getInTransit()));
                            }
                            BigDecimal sumAvailable = sumQty.subtract(sumReserved);
                            if (sumAvailable.compareTo(ZERO) < 0) sumAvailable = ZERO;

                            p.setQuantity(sumQty);
                            p.setCommittedQuantity(sumReserved);
                            p.setInTransitQuantity(sumTransit);
                            p.setAvailableQuantity(sumAvailable);
                            touch(p, dto.user());
                            return invProductRepository.save(p);
                        }))
                .then();
    }

    // -------------------------
    // Batch / MoveBatch
    // -------------------------

    @Override
    public Mono<Void> moveBatch(InvInventoryMoveBatchInDto dto) {
        if (dto.lines() == null || dto.lines().isEmpty()) return Mono.empty();

        List<InvInventoryMoveLineDto> ordered = dto.lines().stream()
                .filter(Objects::nonNull)
                .sorted(Comparator
                        .comparing(InvInventoryMoveLineDto::productId, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(InvInventoryMoveLineDto::warehouseSourceId, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(InvInventoryMoveLineDto::locationSourceId, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(InvInventoryMoveLineDto::warehouseDestinyId, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(InvInventoryMoveLineDto::locationDestinyId, Comparator.nullsLast(Integer::compareTo)))
                .toList();

        return Flux.fromIterable(ordered)
                .concatMap(l -> {
                    if (l.productId() == null) {
                        return Mono.error(new ApplicationException("productId es requerido",
                                ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
                    }
                    if (l.type() == null) {
                        return Mono.error(new ApplicationException("type es requerido",
                                ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
                    }
                    BigDecimal qty = pos(l.quantity(), "quantity");
                    boolean fromQuotation = Boolean.TRUE.equals(l.fromQuotation());

                    return switch (l.type()) {
                        case LOCATION_TRANSFER -> transfer(new TransferCommandInDto(
                                l.productId(),
                                requireField(l.warehouseSourceId(), "warehouseSourceId"),
                                requireField(l.locationSourceId(), "locationSourceId"),
                                requireField(l.warehouseDestinyId(), "warehouseDestinyId"),
                                requireField(l.locationDestinyId(), "locationDestinyId"),
                                qty, dto.reference(), dto.traceInfo(), null));

                        case TRANSIT_TO_STOCK -> receiveFromTransitToLocation(
                                l.productId(),
                                requireField(l.warehouseSourceId(), "warehouseSourceId"),
                                requireField(l.locationSourceId(), "locationSourceId"),
                                requireField(l.warehouseDestinyId(), "warehouseDestinyId"),
                                requireField(l.locationDestinyId(), "locationDestinyId"),
                                qty, fromQuotation, dto.reference(), dto.traceInfo(), null);

                        case PRODUCTION_RECEIPT -> receiveProductionToLocation(
                                l.productId(),
                                requireField(l.warehouseDestinyId(), "warehouseDestinyId"),
                                requireField(l.locationDestinyId(), "locationDestinyId"),
                                qty, fromQuotation, dto.reference(), dto.traceInfo(), null);

                        default -> Mono.error(new ApplicationException("Tipo de movimiento no soportado: " + l.type(),
                                ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
                    };
                })
                .then();
    }

    private Mono<Void> receiveFromTransitToLocation(
            Integer productId,
            Integer fromWarehouseId, Integer fromLocationId,
            Integer toWarehouseId, Integer toLocationId,
            BigDecimal qty, boolean fromQuotation,
            String reference, InventoryTraceInfoDto traceInfo, String user) {

        String u = user != null ? user : "system";
        return getOrCreateInv(productId, fromWarehouseId, fromLocationId)
                .flatMap(from -> getOrCreateInv(productId, toWarehouseId, toLocationId)
                        .flatMap(to -> {
                            BigDecimal t = nz(from.getInTransit());
                            if (t.compareTo(qty) < 0) {
                                return Mono.error(new ApplicationException(
                                        "Traslado excede in_transit en origen. transit=" + t + " move=" + qty,
                                        ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                            }
                            return getProductForUpdate(productId)
                                    .flatMap(p -> {
                                        from.setInTransit(t.subtract(qty));
                                        touch(from, u);
                                        to.setQuantity(nz(to.getQuantity()).add(qty));
                                        if (fromQuotation) {
                                            to.setReserved(nz(to.getReserved()).add(qty));
                                        }
                                        touch(to, u);
                                        return invInventoryRepository.save(from)
                                                .then(invInventoryRepository.save(to))
                                                .then(saveMovement(from.getId(), InventoryMovementTypeEnum.TRANSFER_OUT, qty, reference, toWarehouseId, traceInfo, u))
                                                .then(saveMovement(to.getId(), InventoryMovementTypeEnum.TRANSFER_IN, qty, reference, toWarehouseId, traceInfo, u))
                                                .then(Mono.fromCallable(() -> {
                                                    BigDecimal dCommitted = fromQuotation ? qty : ZERO;
                                                    BigDecimal dAvailable = fromQuotation ? ZERO : qty;
                                                    applyProductDelta(p, qty, dCommitted, qty.negate(), dAvailable);
                                                    touch(p, u);
                                                    return p;
                                                }))
                                                .flatMap(invProductRepository::save);
                                    });
                        }))
                .then();
    }

    private Mono<Void> receiveProductionToLocation(
            Integer productId, Integer warehouseId, Integer locationId,
            BigDecimal qty, boolean fromQuotation,
            String reference, InventoryTraceInfoDto traceInfo, String user) {

        String u = user != null ? user : "system";
        return getOrCreateInv(productId, warehouseId, locationId)
                .flatMap(inv -> getProductForUpdate(productId)
                        .flatMap(p -> {
                            inv.setQuantity(nz(inv.getQuantity()).add(qty));
                            if (fromQuotation) {
                                inv.setReserved(nz(inv.getReserved()).add(qty));
                            }
                            touch(inv, u);
                            return invInventoryRepository.save(inv)
                                    .then(saveMovement(inv.getId(), InventoryMovementTypeEnum.RECEIPT_PROD, qty, reference, null, traceInfo, u))
                                    .then(Mono.fromCallable(() -> {
                                        BigDecimal dCommitted = fromQuotation ? qty : ZERO;
                                        BigDecimal dAvailable = fromQuotation ? ZERO : qty;
                                        applyProductDelta(p, qty, dCommitted, ZERO, dAvailable);
                                        touch(p, u);
                                        return p;
                                    }))
                                    .flatMap(invProductRepository::save);
                        }))
                .then();
    }

    // -------------------------
    // Putaway
    // -------------------------

    @Override
    public Mono<Void> applyPutawayLine(ApplyPutawayLineInDto in) {
        Integer docId = in.putawayDocId();
        Integer lineId = in.putawayLineId();
        BigDecimal qty = pos(in.qty(), "qty");
        Integer destWh = in.destWarehouseId();
        Integer destLoc = in.destLocationId();
        String user = in.user();
        LocalDateTime now = LocalDateTime.now();

        return putawayDocRepository.findById(docId)
                .switchIfEmpty(Mono.error(new ApplicationException(
                        "No existe InvPutawayDoc id=" + docId,
                        ErrorInvEnum.ERROR_NOT_FOUND.getCode(), HttpStatus.NOT_FOUND)))
                .flatMap(doc -> {
                    String reference = (doc.getRefCode() != null && !doc.getRefCode().isBlank())
                            ? doc.getRefCode()
                            : (doc.getRefType() + "-" + doc.getRefId());

                    if (!ACTIVE.equalsIgnoreCase(nzText(doc.getRecordState()))) {
                        return Mono.error(new ApplicationException(
                                "PutawayDoc no está ACTIVE. id=" + docId + " recordState=" + doc.getRecordState(),
                                ErrorInvEnum.ERROR_NOT_FOUND.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                    }
                    if (!InvPutAwayStatusEnum.PENDING.getValue().equalsIgnoreCase(nzText(doc.getStatus()))) {
                        return Mono.error(new ApplicationException(
                                "PutawayDoc no está PENDING. id=" + docId + " status=" + doc.getStatus(),
                                ErrorInvEnum.ERROR_NOT_FOUND.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                    }

                    return putawayLineRepository.findById(lineId)
                            .switchIfEmpty(Mono.error(new ApplicationException(
                                    "No existe InvPutawayLine id=" + lineId,
                                    ErrorInvEnum.ERROR_NOT_FOUND.getCode(), HttpStatus.NOT_FOUND)))
                            .flatMap(line -> {
                                if (!ACTIVE.equalsIgnoreCase(nzText(line.getRecordState()))) {
                                    return Mono.error(new ApplicationException(
                                            "PutawayLine no está ACTIVE. id=" + lineId,
                                            ErrorInvEnum.ERROR_NOT_FOUND.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                                }
                                if (!Objects.equals(line.getPutawayDocId(), docId)) {
                                    return Mono.error(new ApplicationException(
                                            "PutawayLine no pertenece al doc. lineId=" + lineId + " docId=" + docId,
                                            ErrorInvEnum.ERROR_NOT_FOUND.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                                }

                                Integer transitWh = doc.getStagingWarehouseId();
                                Integer transitLoc = doc.getStagingLocationId();

                                BigDecimal total = nz(line.getQtyTotal());
                                BigDecimal received = nz(line.getQtyReceived());
                                BigDecimal put = nz(line.getQtyPutaway());

                                if (received.compareTo(total) > 0) {
                                    return Mono.error(new ApplicationException(
                                            "QtyReceived no puede exceder QtyTotal.",
                                            ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                                }

                                BigDecimal availableToPutaway = received.subtract(put);
                                if (availableToPutaway.signum() <= 0) {
                                    return Mono.error(new ApplicationException(
                                            "No hay cantidad recibida pendiente por almacenar. availableToPutaway=" + availableToPutaway,
                                            ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                                }
                                if (availableToPutaway.compareTo(scale(qty)) < 0) {
                                    return Mono.error(new ApplicationException(
                                            "qty excede lo recibido pendiente. availableToPutaway=" + availableToPutaway + " qty=" + qty,
                                            ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                                }

                                boolean makeToOrder = Boolean.TRUE.equals(line.getMakeToOrder());
                                InvInventoryMoveLineDto moveLine = new InvInventoryMoveLineDto(
                                        line.getProductId(),
                                        transitWh, transitLoc,
                                        destWh, destLoc,
                                        scale(qty),
                                        InvInventoryMoveTypeEnum.TRANSIT_TO_STOCK,
                                        makeToOrder
                                );

                                return moveBatch(new InvInventoryMoveBatchInDto(reference, in.traceInfo(), List.of(moveLine)))
                                        .then(Mono.fromCallable(() -> {
                                            line.setQtyPutaway(put.add(scale(qty)));
                                            line.setLastUpdate(now);
                                            line.setLastModifiedBy(user);
                                            return line;
                                        }))
                                        .flatMap(putawayLineRepository::save)
                                        .then(putawayLineRepository.findAllByPutawayDocIdAndRecordStateIn(docId, List.of(ACTIVE))
                                                .flatMap(allLines -> {
                                                    boolean allClosed = allLines.stream()
                                                            .allMatch(x -> nz(x.getQtyTotal()).subtract(nz(x.getQtyPutaway())).signum() <= 0);
                                                    if (allClosed) {
                                                        doc.setStatus(InvPutAwayStatusEnum.CLOSED.getValue());
                                                        doc.setLastUpdate(now);
                                                        doc.setLastModifiedBy(user);
                                                        return putawayDocRepository.save(doc).then();
                                                    }
                                                    return Mono.empty();
                                                }));
                            });
                });
    }

    @Override
    public Mono<Void> applyPutAwayBatch(ApplyPutawayBatchInDto in) {
        if (in.lines() == null || in.lines().isEmpty()) return Mono.empty();
        Integer docId = in.putawayDocId();
        String user = in.user();

        return Flux.fromIterable(in.lines())
                .filter(Objects::nonNull)
                .concatMap(l -> applyPutawayLine(new ApplyPutawayLineInDto(
                        docId,
                        l.putawayLineId(),
                        l.qty(),
                        l.destWarehouseId(),
                        l.destLocationId(),
                        "PUR-BATCH-" + docId + "-" + l.putawayLineId(),
                        in.traceInfo(),
                        user)))
                .then();
    }

    @Override
    public Mono<Void> receivePutawayLine(ApplyReceivePutawayInDto in) {
        if (in.qtyReceived() == null || in.qtyReceived().signum() <= 0) {
            return Mono.error(new ApplicationException("Cantidad recibida inválida",
                    ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
        }
        return putawayLineRepository.findById(in.putawayLineId())
                .switchIfEmpty(Mono.error(new ApplicationException("Putaway line no encontrada",
                        ErrorInvEnum.ERROR_NOT_FOUND.getCode(), HttpStatus.NOT_FOUND)))
                .flatMap(line -> {
                    BigDecimal total = nz(line.getQtyTotal());
                    BigDecimal received = nz(line.getQtyReceived());
                    BigDecimal putaway = nz(line.getQtyPutaway());
                    BigDecimal newReceived = received.add(in.qtyReceived());

                    if (newReceived.compareTo(total) > 0) {
                        return Mono.error(new ApplicationException("No puedes recibir más de lo esperado",
                                ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                    }
                    if (putaway.compareTo(newReceived) > 0) {
                        return Mono.error(new ApplicationException("Inconsistencia: putaway excede recibido",
                                ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY));
                    }
                    line.setQtyReceived(newReceived);
                    line.setLastUpdate(LocalDateTime.now());
                    line.setLastModifiedBy(in.user());
                    return putawayLineRepository.save(line);
                })
                .then();
    }

    @Override
    public Mono<Void> registerFromProductionFinish(RegisterPutAwayFromProductionFinishInDto in) {
        BigDecimal qty = pos(in.producedQty(), "producedQty");
        String user = in.user();
        LocalDateTime now = LocalDateTime.now();

        // 1) IN_TRANSIT from production
        AdjustInTransitCommandInDto transitDto = new AdjustInTransitCommandInDto(
                in.finishedProductId(), in.stagingWarehouseId(), in.stagingLocationId(),
                qty, in.refCode(), "production_finish", null, user);

        return adjustInTransit(transitDto)
                .then(putawayDocRepository.findByRefTypeAndRefIdAndRecordState(
                        InvPutAwayRefTypeEnum.PRD_OP, in.productionOrderId(), ACTIVE)
                        .flatMap(doc -> {
                            doc.setRefCode(in.refCode());
                            doc.setStagingWarehouseId(in.stagingWarehouseId());
                            doc.setStagingLocationId(in.stagingLocationId());
                            if (doc.getStatus() == null) doc.setStatus(InvPutAwayStatusEnum.PENDING.getValue());
                            doc.setLastUpdate(now);
                            doc.setLastModifiedBy(user);
                            return putawayDocRepository.save(doc);
                        })
                        .switchIfEmpty(Mono.defer(() -> {
                            InvPutawayDoc newDoc = InvPutawayDoc.builder()
                                    .refType(InvPutAwayRefTypeEnum.PRD_OP.getValue())
                                    .refId(in.productionOrderId())
                                    .refCode(in.refCode())
                                    .status(InvPutAwayStatusEnum.PENDING.getValue())
                                    .stagingWarehouseId(in.stagingWarehouseId())
                                    .stagingLocationId(in.stagingLocationId())
                                    .build();
                            return putawayDocRepository.save(newDoc);
                        }))
                        .flatMap(doc -> putawayLineRepository.findByPutawayDocIdAndProductIdAndRecordState(
                                        doc.getId(), in.finishedProductId(), ACTIVE)
                                .flatMap(line -> {
                                    BigDecimal newTotal = scale(nz(line.getQtyTotal()).add(scale(qty)));
                                    line.setQtyTotal(newTotal);
                                    if (line.getMakeToOrder() == null) {
                                        line.setMakeToOrder(in.makeToOrder());
                                    }
                                    line.setLastUpdate(now);
                                    line.setLastModifiedBy(user);
                                    return putawayLineRepository.save(line);
                                })
                                .switchIfEmpty(Mono.defer(() -> {
                                    InvPutawayLine newLine = InvPutawayLine.builder()
                                            .putawayDocId(doc.getId())
                                            .productId(in.finishedProductId())
                                            .qtyTotal(scale(qty))
                                            .qtyPutaway(scale(BigDecimal.ZERO))
                                            .makeToOrder(in.makeToOrder())
                                            .build();
                                    return putawayLineRepository.save(newLine);
                                }))))
                .then();
    }

    @Override
    public Mono<Void> registerFromPurchaseReceipt(RegisterPutAwayFromPurchaseReceiptInDto in) {
        String user = in.user();
        LocalDateTime now = LocalDateTime.now();

        if (in.receivedLines() == null) {
            return Mono.error(new ApplicationException("receivedLines es requerido",
                    ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
        }

        return putawayDocRepository.findByRefTypeAndRefIdAndRecordState(
                        InvPutAwayRefTypeEnum.PUR_PO, in.poId(), ACTIVE)
                .flatMap(doc -> {
                    doc.setRefCode(in.refCode());
                    doc.setStagingWarehouseId(in.stagingWarehouseId());
                    doc.setStagingLocationId(in.stagingLocationId());
                    if (doc.getStatus() == null) doc.setStatus(InvPutAwayStatusEnum.PENDING.getValue());
                    doc.setLastUpdate(now);
                    doc.setLastModifiedBy(user);
                    return putawayDocRepository.save(doc);
                })
                .switchIfEmpty(Mono.defer(() -> {
                    InvPutawayDoc newDoc = InvPutawayDoc.builder()
                            .refType(InvPutAwayRefTypeEnum.PUR_PO.getValue())
                            .refId(in.poId())
                            .refCode(in.refCode())
                            .status(InvPutAwayStatusEnum.PENDING.getValue())
                            .stagingWarehouseId(in.stagingWarehouseId())
                            .stagingLocationId(in.stagingLocationId())
                            .build();
                    return putawayDocRepository.save(newDoc);
                }))
                .flatMap(doc -> {
                    final Integer docId = doc.getId();
                    List<InventoryLineDto> received = in.receivedLines().stream()
                            .filter(Objects::nonNull)
                            .toList();
                    return Flux.fromIterable(received)
                            .concatMap(l -> {
                                Integer productId = l.productId();
                                BigDecimal qty = pos(l.quantity(), "receivedLines.quantity");
                                return putawayLineRepository.findByPutawayDocIdAndProductIdAndRecordState(docId, productId, ACTIVE)
                                        .flatMap(line -> {
                                            BigDecimal newTotal = scale(nz(line.getQtyTotal()).add(scale(qty)));
                                            line.setQtyTotal(newTotal);
                                            line.setLastUpdate(now);
                                            line.setLastModifiedBy(user);
                                            if (line.getQtyReceived() == null) {
                                                line.setQtyReceived(scale(BigDecimal.ZERO));
                                            }
                                            return putawayLineRepository.save(line);
                                        })
                                        .switchIfEmpty(Mono.defer(() -> {
                                            InvPutawayLine newLine = InvPutawayLine.builder()
                                                    .putawayDocId(docId)
                                                    .productId(productId)
                                                    .qtyTotal(scale(qty))
                                                    .qtyPutaway(scale(BigDecimal.ZERO))
                                                    .qtyReceived(scale(BigDecimal.ZERO))
                                                    .build();
                                            return putawayLineRepository.save(newLine);
                                        }));
                            })
                            .then();
                });
    }

    // -------------------------
    // Allocation
    // -------------------------

    @Override
    public Mono<AllocationResult> allocateByAvailability(List<InventoryLineDto> demands) {
        if (demands == null || demands.isEmpty()) {
            return Mono.just(new AllocationResult(List.of(), List.of()));
        }
        List<Integer> productIds = demands.stream()
                .map(InventoryLineDto::productId)
                .distinct()
                .toList();

        return invInventoryRepository.findAvailablePositionsByProductIds(
                        new FindAvailablePositionsInDto(productIds, null,
                                List.of(CommonRecordStateEnum.ACTIVE)))
                .map(positions -> {
                    Map<Integer, List<InvInventoryAvailablePositionOutDto>> byProduct = new LinkedHashMap<>();
                    for (var pos : positions) {
                        byProduct.computeIfAbsent(pos.productId(), k -> new ArrayList<>()).add(pos);
                    }

                    List<InventoryLineOutDto> allocated = new ArrayList<>();
                    List<InventoryMissingLineOutDto> missing = new ArrayList<>();

                    for (InventoryLineDto demand : demands) {
                        BigDecimal remaining = scale(demand.quantity());
                        List<InvInventoryAvailablePositionOutDto> candidates =
                                byProduct.getOrDefault(demand.productId(), List.of());

                        for (var pos : candidates) {
                            if (remaining.signum() <= 0) break;
                            BigDecimal available = nz(pos.available());
                            if (available.signum() <= 0) continue;
                            BigDecimal take = available.min(remaining);
                            allocated.add(new InventoryLineOutDto(demand.productId(), pos.warehouseId(), pos.locationId(), take));
                            remaining = remaining.subtract(take).setScale(2, RoundingMode.HALF_UP);
                        }

                        if (remaining.signum() > 0) {
                            missing.add(new InventoryMissingLineOutDto(demand.productId(), demand.warehouseId(), remaining));
                        }
                    }
                    return new AllocationResult(allocated, missing);
                });
    }

    // -------------------------
    // Private helpers
    // -------------------------

    private Mono<InvInventory> getOrCreateInv(Integer productId, Integer warehouseId, Integer locationId) {
        return invInventoryRepository.findActiveForUpdate(productId, warehouseId, locationId)
                .switchIfEmpty(Mono.defer(() -> {
                    InvInventory i = new InvInventory();
                    i.setProductId(productId);
                    i.setWarehouseId(warehouseId);
                    i.setLocationId(locationId);
                    i.setQuantity(ZERO);
                    i.setReserved(ZERO);
                    i.setInTransit(ZERO);
                    return invInventoryRepository.save(i);
                }));
    }

    private Mono<InvProduct> getProductForUpdate(Integer productId) {
        return invProductRepository.findActiveForUpdate(productId)
                .switchIfEmpty(Mono.error(new ApplicationException(
                        "Producto inventario no encontrado: " + productId,
                        ErrorInvEnum.ERROR_NOT_FOUND.getCode(), HttpStatus.NOT_FOUND)));
    }

    private Mono<Void> saveMovement(Integer inventoryId, InventoryMovementTypeEnum type,
                                    BigDecimal qty, String reference,
                                    Integer destinationWarehouseId,
                                    InventoryTraceInfoDto trace, String user) {
        InvInventoryMovement mv = new InvInventoryMovement();
        mv.setInventoryId(inventoryId);
        mv.setMovementType(type.getValue());
        mv.setQuantity(scale(qty));
        mv.setMovementDate(LocalDateTime.now());
        mv.setReference(reference);
        mv.setDestinationWarehouseId(destinationWarehouseId);

        if (trace != null) {
            mv.setLotNumber(trace.lotNumber());
            mv.setSerialNumber(trace.serialNumber());
            mv.setExpirationDate((trace.expirationDate() == null) ? null : trace.expirationDate().toLocalDate());
        }

        return invInventoryMovementRepository.save(mv).then();
    }

    private void applyProductDelta(InvProduct p,
                                   BigDecimal dQty, BigDecimal dCommitted,
                                   BigDecimal dTransit, BigDecimal dAvailable) {
        BigDecimal newQty = nz(p.getQuantity()).add(nz(dQty));
        BigDecimal newCommitted = nz(p.getCommittedQuantity()).add(nz(dCommitted));
        BigDecimal newTransit = nz(p.getInTransitQuantity()).add(nz(dTransit));
        BigDecimal newAvailable = nz(p.getAvailableQuantity()).add(nz(dAvailable));

        if (newQty.compareTo(ZERO) < 0) throw new IllegalStateException("inv_product.quantity negativa");
        if (newCommitted.compareTo(ZERO) < 0) throw new IllegalStateException("inv_product.committed_quantity negativa");
        if (newTransit.compareTo(ZERO) < 0) throw new IllegalStateException("inv_product.in_transit_quantity negativa");
        if (newAvailable.compareTo(ZERO) < 0) throw new IllegalStateException("inv_product.available_quantity negativa");

        p.setQuantity(newQty);
        p.setCommittedQuantity(newCommitted);
        p.setInTransitQuantity(newTransit);
        p.setAvailableQuantity(newAvailable);
    }

    private void touch(InvInventory i, String user) {
        i.setLastUpdate(LocalDateTime.now());
        i.setLastModifiedBy(user);
    }

    private void touch(InvProduct p, String user) {
        p.setLastUpdate(LocalDateTime.now());
        p.setLastModifiedBy(user);
    }

    private static BigDecimal nz(BigDecimal v) {
        return v == null ? ZERO : scale(v);
    }

    private static BigDecimal scale(BigDecimal v) {
        return v.setScale(2, RoundingMode.HALF_UP);
    }

    private static BigDecimal pos(BigDecimal v, String name) {
        if (v == null) throw new IllegalArgumentException(name + " es requerido");
        BigDecimal n = scale(v);
        if (n.compareTo(ZERO) <= 0) throw new IllegalArgumentException(name + " debe ser > 0");
        return n;
    }

    private static String nzText(String v) {
        return v == null ? "" : v;
    }

    private static Integer requireField(Integer v, String name) {
        if (v == null) throw new IllegalArgumentException(name + " es requerido");
        return v;
    }

    private static InventoryPurposeTypeEnum resolvedPurpose(String purposeType) {
        if ("production".equalsIgnoreCase(purposeType)) return InventoryPurposeTypeEnum.PRODUCTION;
        return InventoryPurposeTypeEnum.SALES;
    }
}
