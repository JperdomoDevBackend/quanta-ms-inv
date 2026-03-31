package com.quanta.ms.inv.application.dto.in.command;

import com.quanta.ms.inv.application.dto.in.InventoryTraceInfoDto;

import java.math.BigDecimal;

public record ShipToCustomerCommandInDto(
        Integer productId,
        Integer warehouseId,
        Integer locationId,
        BigDecimal quantity,
        boolean consumeFromReserved,
        boolean trackInTransitByLocation,
        String reference,
        InventoryTraceInfoDto traceInfo,
        String user
) {}
