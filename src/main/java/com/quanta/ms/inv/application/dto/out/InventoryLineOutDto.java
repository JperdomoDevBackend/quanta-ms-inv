package com.quanta.ms.inv.application.dto.out;

import java.math.BigDecimal;

public record InventoryLineOutDto(
        Integer productId,
        Integer warehouseId,
        Integer locationId,
        BigDecimal quantity
) {}
