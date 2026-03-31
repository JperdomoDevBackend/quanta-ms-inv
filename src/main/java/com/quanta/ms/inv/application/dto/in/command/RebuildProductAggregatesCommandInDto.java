package com.quanta.ms.inv.application.dto.in.command;

public record RebuildProductAggregatesCommandInDto(
        Integer productId,
        String user
) {}
