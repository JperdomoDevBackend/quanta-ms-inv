package com.quanta.ms.inv.application.dto.in.mrp;

import com.quanta.ms.inv.application.dto.in.InventoryLineDto;

import java.util.List;

public record MrpPrdTaskConsumeMaterialsInDto(
        Integer productionTaskId,
        List<InventoryLineDto> materialsToConsume,
        boolean consumeFromReserved,
        String user
) {}
