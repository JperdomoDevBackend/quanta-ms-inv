package com.quanta.ms.inv.application.dto.in.mrp;

import com.quanta.ms.inv.application.dto.in.InventoryLineDto;

import java.util.List;

public record MrpPoReceiptInDto(
        Integer poId,
        Integer stagingWarehouseId,
        Integer stagingLocationId,
        List<InventoryLineDto> receivedLines,
        String user
) {}
