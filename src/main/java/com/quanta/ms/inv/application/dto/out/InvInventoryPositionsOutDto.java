package com.quanta.ms.inv.application.dto.out;

public record InvInventoryPositionsOutDto(
        Integer warehouseId,
        String warehouseName,
        Integer locationId,
        String locationName,
        String inTransitQtyUnit,
        String committedQtyUnit,
        String availableQtyUnit
) {}
