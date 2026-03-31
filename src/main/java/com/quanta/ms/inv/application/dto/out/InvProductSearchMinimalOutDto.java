package com.quanta.ms.inv.application.dto.out;

import java.math.BigDecimal;

public record InvProductSearchMinimalOutDto(
        Integer id,
        String name,
        String code,
        String description,
        String unit,
        BigDecimal estimatedUnitPrice,
        Integer locationId,
        Integer warehouseId
) {}
