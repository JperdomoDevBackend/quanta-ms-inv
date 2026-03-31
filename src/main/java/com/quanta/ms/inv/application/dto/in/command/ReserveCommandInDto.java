package com.quanta.ms.inv.application.dto.in.command;

import java.math.BigDecimal;

public record ReserveCommandInDto(
        Integer productId,
        Integer warehouseId,
        Integer locationId,
        BigDecimal quantity,
        String purposeType,
        String reference,
        String user
) {}
