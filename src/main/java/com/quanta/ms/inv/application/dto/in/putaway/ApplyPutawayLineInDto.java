package com.quanta.ms.inv.application.dto.in.putaway;

import com.quanta.ms.inv.application.dto.in.InventoryTraceInfoDto;

import java.math.BigDecimal;

public record ApplyPutawayLineInDto(
        Integer putawayDocId,
        Integer putawayLineId,
        BigDecimal qty,
        Integer destWarehouseId,
        Integer destLocationId,
        String reference,
        InventoryTraceInfoDto traceInfo,
        String user
) {}
