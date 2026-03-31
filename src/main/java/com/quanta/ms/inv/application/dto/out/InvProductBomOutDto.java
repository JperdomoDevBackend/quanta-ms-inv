package com.quanta.ms.inv.application.dto.out;

import java.math.BigDecimal;

public record InvProductBomOutDto(
        Integer id,
        Integer productId,
        Integer materialId,
        BigDecimal quantity
) {}
