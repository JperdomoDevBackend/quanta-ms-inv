package com.quanta.ms.inv.application.dto.in.mrp;

import com.quanta.ms.inv.application.dto.in.InventoryLineDto;

import java.util.List;

public record MrpSalesAllocateInDto(
        Integer salesOrderId,
        List<InventoryLineDto> requestedFinalProducts,
        String user
) {}
