package com.quanta.ms.inv.application.dto.out;

public record InvWarehouseOutDto(
        Integer id,
        String code,
        String name,
        String description,
        Boolean isActive
) {}
