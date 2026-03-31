package com.quanta.ms.inv.application.impl;

import com.quanta.common.exception.exceptions.ApplicationException;
import com.quanta.ms.inv.application.dto.in.InventoryLineDto;
import com.quanta.ms.inv.application.dto.in.command.*;
import com.quanta.ms.inv.application.dto.in.mrp.*;
import com.quanta.ms.inv.application.dto.in.mrpreservation.*;
import com.quanta.ms.inv.application.dto.out.AllocationResult;
import com.quanta.ms.inv.application.dto.out.InventoryLineOutDto;
import com.quanta.ms.inv.application.port.interactor.IInvMrpReservationService;
import com.quanta.ms.inv.application.port.interactor.IInventoryLedgerTxService;
import com.quanta.ms.inv.application.port.interactor.IInventoryMrpSalesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class InventoryMrpSalesService implements IInventoryMrpSalesService {

    private static final String REF_TYPE_SALES_ORDER = "SALES_ORDER";
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    private final IInventoryLedgerTxService inventoryLedgerTxService;
    private final IInvMrpReservationService invMrpReservationService;

    @Override
    public Mono<AllocationResult> onSalesQuoteApprovedAllocate(MrpSalesAllocateInDto dto) {
        if (dto.salesOrderId() == null) {
            return Mono.error(new ApplicationException("salesOrderId es requerido",
                    ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
        }
        if (dto.user() == null || dto.user().trim().isEmpty()) {
            return Mono.error(new ApplicationException("user es requerido",
                    ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
        }
        if (dto.requestedFinalProducts() == null || dto.requestedFinalProducts().isEmpty()) {
            return Mono.just(new AllocationResult(List.of(), List.of()));
        }

        // Idempotence: check existing open reservations
        return invMrpReservationService.getLines(new MrpReservationKeyInDto(REF_TYPE_SALES_ORDER, dto.salesOrderId()))
                .flatMap(existing -> {
                    if (existing != null && !existing.isEmpty()) {
                        List<InventoryLineOutDto> open = existing.stream()
                                .filter(Objects::nonNull)
                                .filter(l -> l.qtyOpen() != null && l.qtyOpen().signum() > 0)
                                .map(l -> new InventoryLineOutDto(l.productId(), l.warehouseId(), l.locationId(),
                                        scale(l.qtyOpen())))
                                .sorted(Comparator.comparing(InventoryLineOutDto::productId)
                                        .thenComparing(InventoryLineOutDto::warehouseId)
                                        .thenComparing(InventoryLineOutDto::locationId))
                                .toList();
                        if (!open.isEmpty()) {
                            return Mono.just(new AllocationResult(open, List.of()));
                        }
                    }
                    return doAllocateAndReserve(dto);
                });
    }

    private Mono<AllocationResult> doAllocateAndReserve(MrpSalesAllocateInDto dto) {
        String ref = "SO_ALLOC:" + dto.salesOrderId();
        List<InventoryLineDto> requestedProducts = dto.requestedFinalProducts();

        List<InventoryLineDto> pinned = requestedProducts.stream()
                .filter(Objects::nonNull)
                .filter(l -> l.locationId() != null)
                .toList();

        List<InventoryLineDto> flexible = requestedProducts.stream()
                .filter(Objects::nonNull)
                .filter(l -> l.locationId() == null)
                .toList();

        List<InventoryLineOutDto> reservedLines = new ArrayList<>();

        return Flux.fromIterable(pinned)
                .concatMap(req -> {
                    BigDecimal requested = scale(req.quantity());
                    return inventoryLedgerTxService.reserveUpTo(new ReserveUpToCommandInDto(
                                    req.productId(), req.warehouseId(), req.locationId(),
                                    requested, "sales", ref, dto.user()))
                            .flatMap(r -> {
                                BigDecimal reserved = scale(r);
                                if (reserved.compareTo(requested) < 0) {
                                    String rollbackRef = "SO_ALLOC_ROLLBACK:" + dto.salesOrderId();
                                    Mono<Void> extraUnreserve = reserved.signum() > 0
                                            ? inventoryLedgerTxService.unreserve(new ReserveCommandInDto(
                                            req.productId(), req.warehouseId(), req.locationId(),
                                            reserved, "sales", rollbackRef, dto.user()))
                                            : Mono.empty();
                                    return rollbackUnreserve(rollbackRef, reservedLines, dto.user())
                                            .then(extraUnreserve)
                                            .then(Mono.<Void>error(new ApplicationException(
                                                    "Inventario insuficiente (pinned) para productId=" + req.productId(),
                                                    ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY)));
                                }
                                reservedLines.add(new InventoryLineOutDto(req.productId(), req.warehouseId(), req.locationId(), reserved));
                                return Mono.<Void>empty();
                            });
                })
                .then(Mono.defer(() -> {
                    if (flexible.isEmpty()) {
                        return persistSalesAndReturn(dto, reservedLines, ref);
                    }
                    return processFlexibleSales(dto, flexible, reservedLines, ref);
                }));
    }

    private Mono<AllocationResult> processFlexibleSales(MrpSalesAllocateInDto dto,
                                                          List<InventoryLineDto> flexible,
                                                          List<InventoryLineOutDto> reservedLines,
                                                          String ref) {
        Map<DemandKey, BigDecimal> demandByKey = new LinkedHashMap<>();
        for (InventoryLineDto req : flexible) {
            DemandKey k = new DemandKey(req.productId(), req.warehouseId());
            demandByKey.merge(k, scale(req.quantity()), BigDecimal::add);
        }

        List<InventoryLineDto> aggregatedDemands = demandByKey.entrySet().stream()
                .map(e -> new InventoryLineDto(e.getKey().productId(), e.getKey().warehouseId(), null, e.getValue()))
                .toList();

        return inventoryLedgerTxService.allocateByAvailability(aggregatedDemands)
                .flatMap(allocation -> {
                    if (allocation.missingLines() != null && !allocation.missingLines().isEmpty()) {
                        return rollbackUnreserve("SO_ALLOC_ROLLBACK:" + dto.salesOrderId(), reservedLines, dto.user())
                                .thenReturn(new AllocationResult(List.of(), allocation.missingLines()));
                    }

                    return Flux.fromIterable(allocation.allocatedLines())
                            .concatMap(a -> {
                                BigDecimal requested = scale(a.quantity());
                                return inventoryLedgerTxService.reserveUpTo(new ReserveUpToCommandInDto(
                                                a.productId(), a.warehouseId(), a.locationId(),
                                                requested, "sales", ref, dto.user()))
                                        .flatMap(r -> {
                                            BigDecimal reserved = scale(r);
                                            if (reserved.compareTo(requested) < 0) {
                                                String rollbackRef = "SO_ALLOC_ROLLBACK:" + dto.salesOrderId();
                                                Mono<Void> extraUnreserve = reserved.signum() > 0
                                                        ? inventoryLedgerTxService.unreserve(new ReserveCommandInDto(
                                                        a.productId(), a.warehouseId(), a.locationId(),
                                                        reserved, "sales", rollbackRef, dto.user()))
                                                        : Mono.empty();
                                                return rollbackUnreserve(rollbackRef, reservedLines, dto.user())
                                                        .then(extraUnreserve)
                                                        .then(Mono.<Void>error(new ApplicationException(
                                                                "Concurrencia: no se pudo reservar completamente. productId=" + a.productId(),
                                                                ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY)));
                                            }
                                            reservedLines.add(new InventoryLineOutDto(a.productId(), a.warehouseId(), a.locationId(), reserved));
                                            return Mono.<Void>empty();
                                        });
                            })
                            .then(Mono.defer(() -> persistSalesAndReturn(dto, reservedLines, ref)));
                });
    }

    private Mono<AllocationResult> persistSalesAndReturn(MrpSalesAllocateInDto dto,
                                                          List<InventoryLineOutDto> reservedLines,
                                                          String ref) {
        List<InventoryLineOutDto> sortedLines = reservedLines.stream()
                .sorted(Comparator.comparing(InventoryLineOutDto::productId)
                        .thenComparing(InventoryLineOutDto::warehouseId)
                        .thenComparing(InventoryLineOutDto::locationId))
                .toList();

        List<MrpReservationLineInDto> reservationLines = sortedLines.stream()
                .map(l -> new MrpReservationLineInDto(l.productId(), l.warehouseId(), l.locationId(), scale(l.quantity())))
                .toList();

        return invMrpReservationService.upsertLines(new UpsertMrpReservationLinesInDto(
                        REF_TYPE_SALES_ORDER, dto.salesOrderId(), reservationLines, dto.user()))
                .thenReturn(new AllocationResult(sortedLines, List.of()));
    }

    @Override
    public Mono<Void> onSalesOrderCancelledReleaseReservations(MrpSalesOrderCancelledReleaseInDto dto) {
        if (dto.salesOrderId() == null) {
            return Mono.error(new ApplicationException("salesOrderId es requerido",
                    ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
        }

        return invMrpReservationService.releaseOpen(new ReleaseMrpReservationInDto(
                        REF_TYPE_SALES_ORDER, dto.salesOrderId(), dto.user()))
                .then()
                .onErrorResume(ex -> {
                    // Fallback: unreserve each line directly
                    if (dto.reservedLinesToRelease() == null || dto.reservedLinesToRelease().isEmpty()) {
                        return Mono.empty();
                    }
                    String ref = "SO_CANCEL_RELEASE:" + dto.salesOrderId();
                    List<InventoryLineDto> ordered = dto.reservedLinesToRelease().stream()
                            .filter(Objects::nonNull)
                            .sorted(Comparator.comparing(InventoryLineDto::productId)
                                    .thenComparing(InventoryLineDto::warehouseId)
                                    .thenComparing(InventoryLineDto::locationId))
                            .toList();
                    return Flux.fromIterable(ordered)
                            .concatMap(l -> inventoryLedgerTxService.unreserve(new ReserveCommandInDto(
                                    l.productId(), l.warehouseId(), l.locationId(),
                                    scale(l.quantity()), "sales", ref, dto.user())))
                            .then();
                });
    }

    @Override
    public Mono<Void> onSalesShipmentShipped(MrpSalesShipmentShippedInDto dto) {
        if (dto.shippedLines() == null || dto.shippedLines().isEmpty()) return Mono.empty();

        String ref = "SHIP:" + dto.shipmentId();
        List<InventoryLineDto> ordered = dto.shippedLines().stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(InventoryLineDto::productId)
                        .thenComparing(InventoryLineDto::warehouseId)
                        .thenComparing(InventoryLineDto::locationId))
                .toList();

        return Flux.fromIterable(ordered)
                .concatMap(l -> inventoryLedgerTxService.shipToCustomer(new ShipToCustomerCommandInDto(
                        l.productId(), l.warehouseId(), l.locationId(),
                        scale(l.quantity()),
                        dto.consumeFromReserved(),
                        dto.trackInTransitByLocation(),
                        ref, null, dto.user())))
                .then();
    }

    @Override
    public Mono<Void> onSalesDeliveryConfirmed(MrpSalesDeliveryConfirmedInDto dto) {
        if (dto.deliveredLines() == null || dto.deliveredLines().isEmpty()) return Mono.empty();

        String ref = "DELIVER:" + dto.shipmentId();
        List<InventoryLineDto> ordered = dto.deliveredLines().stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(InventoryLineDto::productId)
                        .thenComparing(InventoryLineDto::warehouseId)
                        .thenComparing(InventoryLineDto::locationId))
                .toList();

        return Flux.fromIterable(ordered)
                .concatMap(l -> inventoryLedgerTxService.confirmDelivery(new ConfirmDeliveryCommandInDto(
                        l.productId(),
                        scale(l.quantity()),
                        dto.trackInTransitByLocation(),
                        dto.trackInTransitByLocation() ? l.warehouseId() : null,
                        dto.trackInTransitByLocation() ? l.locationId() : null,
                        ref, dto.user())))
                .then();
    }

    @Override
    public Mono<Void> onSalesShipmentCancelled(MrpSalesShipmentCancelledInDto dto) {
        if (dto.cancelledLines() == null || dto.cancelledLines().isEmpty()) return Mono.empty();

        String ref = "SHIP_CANCEL:" + dto.shipmentId();
        List<InventoryLineDto> ordered = dto.cancelledLines().stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(InventoryLineDto::productId)
                        .thenComparing(InventoryLineDto::warehouseId)
                        .thenComparing(InventoryLineDto::locationId))
                .toList();

        return Flux.fromIterable(ordered)
                .concatMap(l -> inventoryLedgerTxService.cancelShipment(new CancelShipmentCommandInDto(
                        l.productId(), l.warehouseId(), l.locationId(),
                        scale(l.quantity()),
                        dto.trackInTransitByLocation(),
                        ref, dto.user())))
                .then();
    }

    @Override
    public Mono<Void> onSalesReturnFromCustomerReceived(MrpSalesReturnFromCustomerReceivedInDto dto) {
        if (dto.returnedLines() == null || dto.returnedLines().isEmpty()) return Mono.empty();

        String ref = "CUST_RETURN:" + dto.returnId();
        List<InventoryLineDto> ordered = dto.returnedLines().stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(InventoryLineDto::productId)
                        .thenComparing(InventoryLineDto::warehouseId)
                        .thenComparing(InventoryLineDto::locationId))
                .toList();

        return Flux.fromIterable(ordered)
                .concatMap(l -> inventoryLedgerTxService.returnFromCustomer(new ReturnFromCustomerCommandInDto(
                        l.productId(), l.warehouseId(), l.locationId(),
                        scale(l.quantity()), ref, null, dto.user())))
                .then();
    }

    // -------------------------
    // Private helpers
    // -------------------------

    private record DemandKey(Integer productId, Integer warehouseId) {}

    private Mono<Void> rollbackUnreserve(String ref, List<InventoryLineOutDto> reservedLines, String user) {
        if (reservedLines == null || reservedLines.isEmpty()) return Mono.empty();
        List<InventoryLineOutDto> copy = new ArrayList<>(reservedLines);
        Collections.reverse(copy);
        return Flux.fromIterable(copy)
                .concatMap(l -> inventoryLedgerTxService.unreserve(new ReserveCommandInDto(
                        l.productId(), l.warehouseId(), l.locationId(),
                        scale(l.quantity()), "sales", ref, user)))
                .then();
    }

    private static BigDecimal scale(BigDecimal v) {
        if (v == null) return ZERO;
        return v.setScale(2, RoundingMode.HALF_UP);
    }
}
