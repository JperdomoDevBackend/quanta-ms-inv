package com.quanta.ms.inv.application.dto.in.command;

import com.quanta.domain.reference.enums.inv.InvInventoryMoveTypeEnum;

import java.math.BigDecimal;

public record InvInventoryMoveLineDto(
        Integer productId,
        Integer warehouseSourceId,
        Integer locationSourceId,
        Integer warehouseDestinyId,
        Integer locationDestinyId,
        BigDecimal quantity,
        InvInventoryMoveTypeEnum type,
        Boolean fromQuotation
) {}
