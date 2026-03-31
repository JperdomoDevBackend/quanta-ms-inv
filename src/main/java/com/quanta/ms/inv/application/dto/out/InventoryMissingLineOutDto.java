package com.quanta.ms.inv.application.dto.out;

import java.math.BigDecimal;

public record InventoryMissingLineOutDto(
        Integer productId,
        Integer warehouseId,
        BigDecimal missingQty
) {}
