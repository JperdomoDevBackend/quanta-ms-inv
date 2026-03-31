package com.quanta.ms.inv.application.dto.in.create;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateInvLocationInDto(

        @NotNull(message = "{common.validation.field.required}")
        Integer warehouseId,

        @NotNull(message = "{common.validation.field.required}")
        @Size(max = 50, message = "{common.validation.field.name.size}")
        String code,

        @NotNull(message = "{common.validation.field.required}")
        @Size(max = 255, message = "{common.validation.field.name.size}")
        String name,

        @Size(max = 500, message = "{common.validation.field.name.size}")
        String description,

        @NotNull(message = "{common.validation.field.required}")
        Boolean isActive

) {}
