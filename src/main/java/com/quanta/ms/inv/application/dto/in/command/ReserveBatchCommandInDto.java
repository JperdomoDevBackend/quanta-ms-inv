package com.quanta.ms.inv.application.dto.in.command;

import com.quanta.ms.inv.application.dto.in.InventoryLineDto;

import java.util.List;

public record ReserveBatchCommandInDto(
        List<InventoryLineDto> lines,
        String purposeType,
        String reference,
        String user
) {}
