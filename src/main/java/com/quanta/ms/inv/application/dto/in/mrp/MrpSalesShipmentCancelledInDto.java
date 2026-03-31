package com.quanta.ms.inv.application.dto.in.mrp;

import com.quanta.ms.inv.application.dto.in.InventoryLineDto;

import java.util.List;

public record MrpSalesShipmentCancelledInDto(
        Integer shipmentId,
        List<InventoryLineDto> cancelledLines,
        boolean trackInTransitByLocation,
        String user
) {}
