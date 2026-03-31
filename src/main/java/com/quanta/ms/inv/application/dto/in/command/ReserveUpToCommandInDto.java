package com.quanta.ms.inv.application.dto.in.command;

import java.math.BigDecimal;

public record ReserveUpToCommandInDto(
        Integer productId,
        Integer warehouseId,
        Integer locationId,
        BigDecimal requested,
        String purposeType,
        String reference,
        String user
) {}
