package com.quanta.ms.inv.application.dto.in.putaway;

import java.math.BigDecimal;

public record RegisterPutAwayFromProductionFinishInDto(
        Integer productionOrderId,
        String refCode,
        Integer stagingWarehouseId,
        Integer stagingLocationId,
        Integer finishedProductId,
        BigDecimal producedQty,
        boolean makeToOrder,
        String user
) {}
