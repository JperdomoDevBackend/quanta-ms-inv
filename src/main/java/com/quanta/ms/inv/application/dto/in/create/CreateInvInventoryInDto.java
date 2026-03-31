package com.quanta.ms.inv.application.dto.in.create;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateInvInventoryInDto(

        @NotNull(message = "{common.validation.field.required}")
        Integer productId,

        @NotNull(message = "{common.validation.field.required}")
        Integer warehouseId,

        @NotNull(message = "{common.validation.field.required}")
        BigDecimal quantity,

        BigDecimal reserved,
        BigDecimal inTransit,
        Integer locationId

) {}
