package com.quanta.ms.inv.application.dto.out;

import java.math.BigDecimal;

public record InvPutAwayLineOutDto(
        Integer id,
        Integer putawayDocId,
        Integer productId,
        String unit,
        BigDecimal qtyTotal,
        BigDecimal qtyPutaway,
        BigDecimal qtyReceived,
        Integer defaultWarehouseId,
        Integer defaultLocationId,
        Boolean makeToOrder
) {}
