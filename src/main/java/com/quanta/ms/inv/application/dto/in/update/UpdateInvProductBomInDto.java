package com.quanta.ms.inv.application.dto.in.update;

import java.math.BigDecimal;

public record UpdateInvProductBomInDto(
        Integer id,
        Integer productId,
        Integer materialId,
        BigDecimal quantity
) {}
