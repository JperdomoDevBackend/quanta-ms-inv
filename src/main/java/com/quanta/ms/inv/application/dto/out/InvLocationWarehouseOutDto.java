package com.quanta.ms.inv.application.dto.out;

public record InvLocationWarehouseOutDto(
        Integer idLocation,
        String codeLocation,
        String nameLocation,
        Integer warehouseId,
        String codeWarehouse,
        String nameWarehouse
) {}
