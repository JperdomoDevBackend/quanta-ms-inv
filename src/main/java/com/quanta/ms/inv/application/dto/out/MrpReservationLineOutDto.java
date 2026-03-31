package com.quanta.ms.inv.application.dto.out;

import java.math.BigDecimal;

public record MrpReservationLineOutDto(
        Integer productId,
        Integer warehouseId,
        Integer locationId,
        BigDecimal qtyReserved,
        BigDecimal qtyConsumed,
        BigDecimal qtyReleased,
        BigDecimal qtyOpen
) {}
