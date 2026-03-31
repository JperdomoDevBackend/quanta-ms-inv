package com.quanta.ms.inv.application.dto.in.mrp;

import java.math.BigDecimal;

public record MrpPrdReceiveFinishedGoodsInDto(
        Integer productionOrderId,
        Integer finishedProductId,
        Integer warehouseId,
        Integer locationId,
        BigDecimal producedQty,
        boolean makeToOrder,
        String user
) {}
