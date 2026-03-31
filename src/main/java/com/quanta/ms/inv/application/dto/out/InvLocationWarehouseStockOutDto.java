package com.quanta.ms.inv.application.dto.out;

import java.math.BigDecimal;

public record InvLocationWarehouseStockOutDto(
        Integer idLocation,
        String codeLocation,
        String nameLocation,
        Integer warehouseId,
        String codeWarehouse,
        String nameWarehouse,
        BigDecimal quantity,
        BigDecimal reserved,
        BigDecimal available
) {}
