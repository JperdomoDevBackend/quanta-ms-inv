package com.quanta.ms.inv.application.impl;

import com.quanta.common.exception.exceptions.ApplicationException;
import com.quanta.ms.inv.application.dto.in.InventoryLineDto;
import com.quanta.ms.inv.application.dto.in.command.*;
import com.quanta.ms.inv.application.dto.in.mrp.*;
import com.quanta.ms.inv.application.dto.in.mrpreservation.*;
import com.quanta.ms.inv.application.dto.in.putaway.RegisterPutAwayFromProductionFinishInDto;
import com.quanta.ms.inv.application.dto.out.AllocationResult;
import com.quanta.ms.inv.application.dto.out.InventoryLineOutDto;
import com.quanta.ms.inv.application.port.interactor.IInvMrpReservationService;
import com.quanta.ms.inv.application.port.interactor.IInventoryLedgerTxService;
import com.quanta.ms.inv.application.port.interactor.IInventoryMrpPrdService;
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
public class InventoryMrpPrdService implements IInventoryMrpPrdService {

    private static final String REF_TYPE_PRODUCTION_TASK = "PRODUCTION_TASK";
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    private final IInventoryLedgerTxService inventoryLedgerTxService;
    private final IInvMrpReservationService invMrpReservationService;

    @Override
    public Mono<AllocationResult> onProductionTaskStartValidateMaterials(MrpPrdTaskValidateMaterialsInDto dto) {
        if (dto.productionTaskId() == null) {
            return Mono.error(new ApplicationException("productionTaskId es requerido",
                    ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
        }
        if (dto.user() == null || dto.user().trim().isEmpty()) {
            return Mono.error(new ApplicationException("user es requerido",
                    ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
        }
        if (dto.requiredMaterialsForTask() == null || dto.requiredMaterialsForTask().isEmpty()) {
            return Mono.just(new AllocationResult(List.of(), List.of()));
        }

        // Idempotence: check existing open reservations
        return invMrpReservationService.getLines(new MrpReservationKeyInDto(REF_TYPE_PRODUCTION_TASK, dto.productionTaskId()))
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
                    return doValidateAndReserve(dto);
                });
    }

    private Mono<AllocationResult> doValidateAndReserve(MrpPrdTaskValidateMaterialsInDto dto) {
        String ref = "TASK_VALIDATE:" + dto.productionTaskId();
        List<InventoryLineDto> materials = dto.requiredMaterialsForTask();

        List<InventoryLineDto> pinned = materials.stream()
                .filter(Objects::nonNull)
                .filter(l -> l.locationId() != null)
                .toList();

        List<InventoryLineDto> flexible = materials.stream()
                .filter(Objects::nonNull)
                .filter(l -> l.locationId() == null)
                .toList();

        List<InventoryLineOutDto> reservedLines = new ArrayList<>();

        return Flux.fromIterable(pinned)
                .concatMap(l -> {
                    BigDecimal requested = scale(l.quantity());
                    return inventoryLedgerTxService.reserveUpTo(new ReserveUpToCommandInDto(
                                    l.productId(), l.warehouseId(), l.locationId(),
                                    requested, "production", ref, dto.user()))
                            .flatMap(r -> {
                                BigDecimal reserved = scale(r);
                                if (reserved.compareTo(requested) < 0) {
                                    String rollbackRef = "TASK_VALIDATE_ROLLBACK:" + dto.productionTaskId();
                                    Mono<Void> extraUnreserve = reserved.signum() > 0
                                            ? inventoryLedgerTxService.unreserve(new ReserveCommandInDto(
                                            l.productId(), l.warehouseId(), l.locationId(),
                                            reserved, "production", rollbackRef, dto.user()))
                                            : Mono.empty();
                                    return rollbackUnreserve(rollbackRef, reservedLines, dto.user())
                                            .then(extraUnreserve)
                                            .then(Mono.<Void>error(new ApplicationException(
                                                    "No hay materiales suficientes (pinned) para iniciar tarea " + dto.productionTaskId(),
                                                    ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY)));
                                }
                                reservedLines.add(new InventoryLineOutDto(l.productId(), l.warehouseId(), l.locationId(), reserved));
                                return Mono.<Void>empty();
                            });
                })
                .then(Mono.defer(() -> {
                    if (flexible.isEmpty()) {
                        return persistAndReturn(dto, reservedLines, ref);
                    }
                    return processFlexible(dto, flexible, reservedLines, ref);
                }));
    }

    private Mono<AllocationResult> processFlexible(MrpPrdTaskValidateMaterialsInDto dto,
                                                    List<InventoryLineDto> flexible,
                                                    List<InventoryLineOutDto> reservedLines,
                                                    String ref) {
        Map<DemandKey, BigDecimal> demandByKey = new LinkedHashMap<>();
        for (InventoryLineDto l : flexible) {
            DemandKey k = new DemandKey(l.productId(), l.warehouseId());
            demandByKey.merge(k, scale(l.quantity()), BigDecimal::add);
        }

        List<InventoryLineDto> aggregatedDemands = demandByKey.entrySet().stream()
                .map(e -> new InventoryLineDto(e.getKey().productId(), e.getKey().warehouseId(), null, e.getValue()))
                .toList();

        return inventoryLedgerTxService.allocateByAvailability(aggregatedDemands)
                .flatMap(allocation -> {
                    if (allocation.missingLines() != null && !allocation.missingLines().isEmpty()) {
                        return rollbackUnreserve("TASK_VALIDATE_ROLLBACK:" + dto.productionTaskId(), reservedLines, dto.user())
                                .thenReturn(new AllocationResult(List.of(), allocation.missingLines()));
                    }

                    return Flux.fromIterable(allocation.allocatedLines())
                            .concatMap(a -> {
                                BigDecimal requested = scale(a.quantity());
                                return inventoryLedgerTxService.reserveUpTo(new ReserveUpToCommandInDto(
                                                a.productId(), a.warehouseId(), a.locationId(),
                                                requested, "production", ref, dto.user()))
                                        .flatMap(r -> {
                                            BigDecimal reserved = scale(r);
                                            if (reserved.compareTo(requested) < 0) {
                                                String rollbackRef = "TASK_VALIDATE_ROLLBACK:" + dto.productionTaskId();
                                                Mono<Void> extraUnreserve = reserved.signum() > 0
                                                        ? inventoryLedgerTxService.unreserve(new ReserveCommandInDto(
                                                        a.productId(), a.warehouseId(), a.locationId(),
                                                        reserved, "production", rollbackRef, dto.user()))
                                                        : Mono.empty();
                                                return rollbackUnreserve(rollbackRef, reservedLines, dto.user())
                                                        .then(extraUnreserve)
                                                        .then(Mono.<Void>error(new ApplicationException(
                                                                "Concurrencia: reserva incompleta en task " + dto.productionTaskId() + " productId=" + a.productId(),
                                                                ErrorInvEnum.ERROR_INSUFFICIENT_STOCK.getCode(), HttpStatus.UNPROCESSABLE_ENTITY)));
                                            }
                                            reservedLines.add(new InventoryLineOutDto(a.productId(), a.warehouseId(), a.locationId(), reserved));
                                            return Mono.<Void>empty();
                                        });
                            })
                            .then(Mono.defer(() -> persistAndReturn(dto, reservedLines, ref)));
                });
    }

    private Mono<AllocationResult> persistAndReturn(MrpPrdTaskValidateMaterialsInDto dto,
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
                        REF_TYPE_PRODUCTION_TASK, dto.productionTaskId(), reservationLines, dto.user()))
                .thenReturn(new AllocationResult(sortedLines, List.of()));
    }

    @Override
    public Mono<List<InventoryLineOutDto>> onProductionTaskStartConsumeMaterials(
            MrpPrdTaskConsumeMaterialsInDto dto) {
        if (dto.productionTaskId() == null) {
            return Mono.error(new ApplicationException("productionTaskId es requerido",
                    ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
        }
        if (dto.user() == null || dto.user().trim().isEmpty()) {
            return Mono.error(new ApplicationException("user es requerido",
                    ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
        }
        if (dto.materialsToConsume() == null || dto.materialsToConsume().isEmpty()) {
            return Mono.just(List.of());
        }

        if (dto.consumeFromReserved()) {
            // Aggregate demands and consume via reservation service
            Map<DemandKey, BigDecimal> demandByKey = new LinkedHashMap<>();
            for (InventoryLineDto l : dto.materialsToConsume()) {
                if (l == null) continue;
                DemandKey k = new DemandKey(l.productId(), l.warehouseId());
                demandByKey.merge(k, scale(l.quantity()), BigDecimal::add);
            }

            List<MrpReservationLineInDto> demands = demandByKey.entrySet().stream()
                    .map(e -> new MrpReservationLineInDto(e.getKey().productId(), e.getKey().warehouseId(), null, e.getValue()))
                    .toList();

            return invMrpReservationService.consumeForProduction(new ConsumeMrpReservationInDto(
                            REF_TYPE_PRODUCTION_TASK, dto.productionTaskId(), demands, dto.user()))
                    .thenReturn(demands.stream()
                            .map(d -> new InventoryLineOutDto(d.productId(), d.warehouseId(), d.locationId(), scale(d.quantity())))
                            .toList());
        }

        // Legacy: issue directly with warehouse/location on each line
        String ref = "TASK_ISSUE:" + dto.productionTaskId();
        List<InventoryLineDto> ordered = dto.materialsToConsume().stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(InventoryLineDto::productId)
                        .thenComparing(InventoryLineDto::warehouseId)
                        .thenComparing(InventoryLineDto::locationId))
                .toList();

        return inventoryLedgerTxService.issueBatchToProduction(new IssueBatchToProductionBatchCommandInDto(
                        ordered, false, ref, dto.user()))
                .thenReturn(ordered.stream()
                        .map(l -> new InventoryLineOutDto(l.productId(), l.warehouseId(), l.locationId(), scale(l.quantity())))
                        .toList());
    }

    @Override
    public Mono<Void> onProductionTaskCancelledReturnMaterials(MrpPrdTaskCancelledReturnMaterialsInDto dto) {
        if (dto.productionTaskId() == null) {
            return Mono.error(new ApplicationException("productionTaskId es requerido",
                    ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
        }
        if (dto.user() == null || dto.user().trim().isEmpty()) {
            return Mono.error(new ApplicationException("user es requerido",
                    ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
        }
        if (dto.materialsToReturn() == null || dto.materialsToReturn().isEmpty()) return Mono.empty();

        String ref = "TASK_RETURN:" + dto.productionTaskId();
        List<InventoryLineDto> ordered = dto.materialsToReturn().stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(InventoryLineDto::productId)
                        .thenComparing(InventoryLineDto::warehouseId)
                        .thenComparing(InventoryLineDto::locationId))
                .toList();

        return Flux.fromIterable(ordered)
                .concatMap(l -> inventoryLedgerTxService.returnFromProduction(new ReturnFromProductionCommandInDto(
                        l.productId(), l.warehouseId(), l.locationId(),
                        scale(l.quantity()), ref, null, dto.user())))
                .then();
    }

    @Override
    public Mono<Void> onProductionOrderFinishedReceiveFinishedGoods(MrpPrdReceiveFinishedGoodsInDto dto) {
        String refCode = "OP-" + dto.productionOrderId();
        return inventoryLedgerTxService.registerFromProductionFinish(new RegisterPutAwayFromProductionFinishInDto(
                dto.productionOrderId(),
                refCode,
                dto.warehouseId(),
                dto.locationId(),
                dto.finishedProductId(),
                scale(dto.producedQty()),
                dto.makeToOrder(),
                dto.user()));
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
                        scale(l.quantity()), "production", ref, user)))
                .then();
    }

    private static BigDecimal scale(BigDecimal v) {
        if (v == null) return ZERO;
        return v.setScale(2, RoundingMode.HALF_UP);
    }
}
