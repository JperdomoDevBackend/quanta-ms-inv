package com.quanta.ms.inv.application.dto.in.command;

import com.quanta.ms.inv.application.dto.in.InventoryTraceInfoDto;

import java.util.List;

public record InvInventoryMoveBatchInDto(
        String reference,
        InventoryTraceInfoDto traceInfo,
        List<InvInventoryMoveLineDto> lines
) {}
