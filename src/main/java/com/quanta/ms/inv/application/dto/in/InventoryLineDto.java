package com.quanta.ms.inv.application.dto.in;

import java.math.BigDecimal;

public record InventoryLineDto(
        Integer productId,
        Integer warehouseId,
        Integer locationId,
        BigDecimal quantity
) {}
