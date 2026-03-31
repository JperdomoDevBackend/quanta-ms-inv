package com.quanta.ms.inv.application.dto.in.mrpreservation;

import java.math.BigDecimal;

public record MrpReservationLineInDto(
        Integer productId,
        Integer warehouseId,
        Integer locationId,
        BigDecimal quantity
) {}
