package com.quanta.ms.inv.application.impl;

import com.quanta.common.exception.exceptions.ApplicationException;
import com.quanta.ms.inv.application.dto.in.InventoryLineDto;
import com.quanta.ms.inv.application.dto.in.command.AdjustInTransitCommandInDto;
import com.quanta.ms.inv.application.dto.in.mrp.MrpPoReceiptInDto;
import com.quanta.ms.inv.application.dto.in.mrp.MrpPoRejectedOrCancelledInDto;
import com.quanta.ms.inv.application.dto.in.mrp.MrpPoSentInDto;
import com.quanta.ms.inv.application.dto.in.putaway.RegisterPutAwayFromPurchaseReceiptInDto;
import com.quanta.ms.inv.application.port.interactor.IInventoryLedgerTxService;
import com.quanta.ms.inv.application.port.interactor.IInventoryMrpPurService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class InventoryMrpPurService implements IInventoryMrpPurService {

    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    private final IInventoryLedgerTxService inventoryLedgerTxService;

    @Override
    public Mono<Void> onPurchaseOrderSent(MrpPoSentInDto dto) {
        if (dto.poId() == null) {
            return Mono.error(new ApplicationException("poId es requerido",
                    ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
        }
        if (dto.inTransitLines() == null || dto.inTransitLines().isEmpty()) return Mono.empty();

        String ref = "PO:" + dto.poId();
        List<InventoryLineDto> ordered = dto.inTransitLines().stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(InventoryLineDto::productId)
                        .thenComparing(InventoryLineDto::warehouseId)
                        .thenComparing(InventoryLineDto::locationId))
                .toList();

        return Flux.fromIterable(ordered)
                .concatMap(l -> inventoryLedgerTxService.adjustInTransit(new AdjustInTransitCommandInDto(
                        l.productId(), l.warehouseId(), l.locationId(),
                        scale(l.quantity()),
                        ref, "purchase", null, dto.user())))
                .then();
    }

    @Override
    public Mono<Void> onPurchaseOrderRejectedOrCancelled(MrpPoRejectedOrCancelledInDto dto) {
        if (dto.poId() == null) {
            return Mono.error(new ApplicationException("poId es requerido",
                    ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
        }
        if (dto.cancelTransitLines() == null || dto.cancelTransitLines().isEmpty()) return Mono.empty();

        String ref = "PO_CANCEL:" + dto.poId();
        List<InventoryLineDto> ordered = dto.cancelTransitLines().stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(InventoryLineDto::productId)
                        .thenComparing(InventoryLineDto::warehouseId)
                        .thenComparing(InventoryLineDto::locationId))
                .toList();

        return Flux.fromIterable(ordered)
                .concatMap(l -> inventoryLedgerTxService.adjustInTransit(new AdjustInTransitCommandInDto(
                        l.productId(), l.warehouseId(), l.locationId(),
                        scale(l.quantity()).negate(),
                        ref, "purchase", null, dto.user())))
                .then();
    }

    @Override
    public Mono<Void> onPurchaseOrderReceipt(MrpPoReceiptInDto dto) {
        if (dto.poId() == null) {
            return Mono.error(new ApplicationException("poId es requerido",
                    ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
        }
        if (dto.receivedLines() == null || dto.receivedLines().isEmpty()) return Mono.empty();
        if (dto.stagingWarehouseId() == null || dto.stagingLocationId() == null) {
            return Mono.error(new ApplicationException(
                    "stagingWarehouseId/stagingLocationId requeridos para PO id=" + dto.poId(),
                    ErrorInvEnum.ERROR_REQUIRED_FIELD.getCode(), HttpStatus.BAD_REQUEST));
        }

        String refCode = "PO-" + dto.poId();
        List<InventoryLineDto> filteredLines = dto.receivedLines().stream()
                .filter(Objects::nonNull)
                .map(l -> new InventoryLineDto(l.productId(), l.warehouseId(), l.locationId(), scale(l.quantity())))
                .toList();

        return inventoryLedgerTxService.registerFromPurchaseReceipt(new RegisterPutAwayFromPurchaseReceiptInDto(
                dto.poId(),
                refCode,
                dto.stagingWarehouseId(),
                dto.stagingLocationId(),
                filteredLines,
                dto.user()));
    }

    // -------------------------
    // Private helpers
    // -------------------------

    private static BigDecimal scale(BigDecimal v) {
        if (v == null) return ZERO;
        return v.setScale(2, RoundingMode.HALF_UP);
    }
}
