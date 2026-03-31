package com.quanta.ms.inv.application.dto.in.command;

import com.quanta.ms.inv.application.dto.in.InventoryTraceInfoDto;

import java.math.BigDecimal;

public record TransferCommandInDto(
        Integer productId,
        Integer fromWarehouseId,
        Integer fromLocationId,
        Integer toWarehouseId,
        Integer toLocationId,
        BigDecimal quantity,
        String reference,
        InventoryTraceInfoDto traceInfo,
        String user
) {}
