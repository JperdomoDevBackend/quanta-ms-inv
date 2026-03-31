package com.quanta.ms.inv.application.dto.in.update;

import java.math.BigDecimal;

public record UpdateInvInventoryInDto(
        Integer id,
        Integer productId,
        Integer warehouseId,
        BigDecimal quantity,
        BigDecimal reserved,
        BigDecimal inTransit,
        Integer locationId
) {}
