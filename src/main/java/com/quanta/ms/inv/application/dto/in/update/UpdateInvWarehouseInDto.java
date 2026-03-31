package com.quanta.ms.inv.application.dto.in.update;

public record UpdateInvWarehouseInDto(
        Integer id,
        String code,
        String name,
        String description,
        Boolean isActive
) {}
