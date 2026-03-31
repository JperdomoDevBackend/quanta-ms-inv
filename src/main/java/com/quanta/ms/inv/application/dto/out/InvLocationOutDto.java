package com.quanta.ms.inv.application.dto.out;

public record InvLocationOutDto(
        Integer id,
        Integer warehouseId,
        String code,
        String name,
        String description,
        Boolean isActive
) {}
