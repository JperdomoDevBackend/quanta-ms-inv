package com.quanta.ms.inv.application.dto.out;

import java.math.BigDecimal;

public record InvInventoryOutDto(
        Integer id,
        Integer productId,
        Integer warehouseId,
        BigDecimal quantity,
        BigDecimal reserved,
        BigDecimal inTransit,
        Integer locationId
) {}
