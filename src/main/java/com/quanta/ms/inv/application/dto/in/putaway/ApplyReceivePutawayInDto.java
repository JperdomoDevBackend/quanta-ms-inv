package com.quanta.ms.inv.application.dto.in.putaway;

import java.math.BigDecimal;

public record ApplyReceivePutawayInDto(
        Integer putawayLineId,
        BigDecimal qtyReceived,
        String user
) {}
