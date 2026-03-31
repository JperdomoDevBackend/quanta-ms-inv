package com.quanta.ms.inv.application.dto.in.command;

import com.quanta.ms.inv.application.dto.in.InventoryLineDto;

import java.util.List;

public record IssueBatchToProductionBatchCommandInDto(
        List<InventoryLineDto> lines,
        boolean consumeFromReserved,
        String reference,
        String user
) {}
