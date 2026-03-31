package com.quanta.ms.inv.application.dto.in.command;

import java.math.BigDecimal;

public record ConfirmDeliveryCommandInDto(
        Integer productId,
        BigDecimal quantity,
        boolean trackInTransitByLocation,
        Integer warehouseIdIfTracking,
        Integer locationIdIfTracking,
        String reference,
        String user
) {}
