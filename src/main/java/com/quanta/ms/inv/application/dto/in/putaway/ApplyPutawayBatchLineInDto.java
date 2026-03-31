package com.quanta.ms.inv.application.dto.in.putaway;

import java.math.BigDecimal;

public record ApplyPutawayBatchLineInDto(
        Integer putawayLineId,
        BigDecimal qty,
        Integer destWarehouseId,
        Integer destLocationId
) {}
