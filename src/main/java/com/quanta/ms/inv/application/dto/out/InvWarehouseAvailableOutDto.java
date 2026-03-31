package com.quanta.ms.inv.application.dto.out;

import java.math.BigDecimal;

public record InvWarehouseAvailableOutDto(
        Integer warehouseId,
        BigDecimal available
) {}
