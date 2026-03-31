package com.quanta.ms.inv.application.dto.out;

import java.math.BigDecimal;

public record InvInventoryAvailablePositionOutDto(
        Integer productId,
        Integer warehouseId,
        Integer locationId,
        BigDecimal quantity,
        BigDecimal reserved,
        BigDecimal available
) {}
