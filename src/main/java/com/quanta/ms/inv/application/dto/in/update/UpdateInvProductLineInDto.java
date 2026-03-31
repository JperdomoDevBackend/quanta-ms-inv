package com.quanta.ms.inv.application.dto.in.update;

public record UpdateInvProductLineInDto(
        Integer id,
        String name,
        String description,
        Integer productionModelId
) {}
