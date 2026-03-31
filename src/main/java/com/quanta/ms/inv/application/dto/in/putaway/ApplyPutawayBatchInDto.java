package com.quanta.ms.inv.application.dto.in.putaway;

import com.quanta.ms.inv.application.dto.in.InventoryTraceInfoDto;

import java.util.List;

public record ApplyPutawayBatchInDto(
        Integer putawayDocId,
        List<ApplyPutawayBatchLineInDto> lines,
        InventoryTraceInfoDto traceInfo,
        String user
) {}
