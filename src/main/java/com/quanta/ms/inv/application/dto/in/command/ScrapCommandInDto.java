package com.quanta.ms.inv.application.dto.in.command;

import java.math.BigDecimal;

public record ScrapCommandInDto(
        Integer productId,
        Integer warehouseId,
        Integer locationId,
        BigDecimal quantity,
        boolean consumeFromReserved,
        String reference,
        String user
) {}
