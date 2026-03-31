package com.quanta.ms.inv.application.dto.in.command;

import com.quanta.ms.inv.application.dto.in.InventoryTraceInfoDto;

import java.math.BigDecimal;

public record AdjustInTransitCommandInDto(
        Integer productId,
        Integer warehouseId,
        Integer locationId,
        BigDecimal deltaQty,
        String reference,
        String reason,
        InventoryTraceInfoDto trace,
        String user
) {}
