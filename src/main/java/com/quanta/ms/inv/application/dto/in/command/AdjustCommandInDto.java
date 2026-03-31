package com.quanta.ms.inv.application.dto.in.command;

import com.quanta.ms.inv.application.dto.in.InventoryTraceInfoDto;

import java.math.BigDecimal;

public record AdjustCommandInDto(
        Integer productId,
        Integer warehouseId,
        Integer locationId,
        BigDecimal deltaQty,
        String reason,
        InventoryTraceInfoDto traceInfo,
        String user
) {}
