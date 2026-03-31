package com.quanta.ms.inv.application.dto.in.update;

public record UpdateInvLocationInDto(
        Integer id,
        Integer warehouseId,
        String code,
        String name,
        String description,
        Boolean isActive
) {}
