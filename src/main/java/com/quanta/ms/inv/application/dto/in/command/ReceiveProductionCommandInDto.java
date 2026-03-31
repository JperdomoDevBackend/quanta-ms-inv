package com.quanta.ms.inv.application.dto.in.command;

import java.math.BigDecimal;

public record ReceiveProductionCommandInDto(
        Integer productId,
        Integer warehouseId,
        Integer locationId,
        BigDecimal quantity,
        String reference,
        boolean makeToOrder,
        String user
) {}
