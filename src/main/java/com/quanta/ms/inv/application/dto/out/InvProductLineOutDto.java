package com.quanta.ms.inv.application.dto.out;

public record InvProductLineOutDto(
        Integer id,
        String name,
        String description,
        Integer productionModelId
) {}
