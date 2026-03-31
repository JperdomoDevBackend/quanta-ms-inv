package com.quanta.ms.inv.application.dto.in.command;

import java.math.BigDecimal;

public record CancelShipmentCommandInDto(
        Integer productId,
        Integer warehouseId,
        Integer locationId,
        BigDecimal quantity,
        boolean trackInTransitByLocation,
        String reference,
        String user
) {}
