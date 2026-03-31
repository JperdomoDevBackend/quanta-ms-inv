package com.quanta.ms.inv.application.dto.in.command;

import java.math.BigDecimal;

public record PoTransitCommandInDto(
        Integer productId,
        Integer warehouseId,
        Integer locationId,
        BigDecimal quantity,
        String reference,
        String user
) {}
