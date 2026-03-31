package com.quanta.ms.inv.application.dto.in.putaway;

import com.quanta.ms.inv.application.dto.in.InventoryLineDto;

import java.util.List;

public record RegisterPutAwayFromPurchaseReceiptInDto(
        Integer poId,
        String refCode,
        Integer stagingWarehouseId,
        Integer stagingLocationId,
        List<InventoryLineDto> receivedLines,
        String user
) {}
