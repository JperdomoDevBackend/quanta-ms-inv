package com.quanta.ms.inv.application.dto.in.command;

import com.quanta.ms.inv.application.dto.in.InventoryTraceInfoDto;

import java.math.BigDecimal;

public record ReturnFromProductionCommandInDto(
        Integer productId,
        Integer warehouseId,
        Integer locationId,
        BigDecimal quantity,
        String reference,
        InventoryTraceInfoDto traceInfo,
        String user
) {}
