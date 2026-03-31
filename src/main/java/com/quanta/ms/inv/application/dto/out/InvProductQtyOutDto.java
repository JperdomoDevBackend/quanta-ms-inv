package com.quanta.ms.inv.application.dto.out;

import java.math.BigDecimal;

public record InvProductQtyOutDto(
        Integer id,
        String code,
        String name,
        String description,
        String inTransitQtyUnit,
        String committedQtyUnit,
        String availableQtyUnit,
        BigDecimal estimatedUnitPrice
) {}
