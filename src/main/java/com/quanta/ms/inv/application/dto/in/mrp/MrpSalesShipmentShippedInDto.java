package com.quanta.ms.inv.application.dto.in.mrp;

import com.quanta.ms.inv.application.dto.in.InventoryLineDto;

import java.util.List;

public record MrpSalesShipmentShippedInDto(
        Integer shipmentId,
        List<InventoryLineDto> shippedLines,
        boolean consumeFromReserved,
        boolean trackInTransitByLocation,
        String user
) {}
