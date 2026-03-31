package com.quanta.ms.inv.application.dto.in.mrp;

import com.quanta.ms.inv.application.dto.in.InventoryLineDto;

import java.util.List;

public record MrpSalesDeliveryConfirmedInDto(
        Integer shipmentId,
        List<InventoryLineDto> deliveredLines,
        boolean trackInTransitByLocation,
        String user
) {}
