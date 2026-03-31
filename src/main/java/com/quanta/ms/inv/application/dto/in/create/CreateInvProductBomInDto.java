package com.quanta.ms.inv.application.dto.in.create;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateInvProductBomInDto(

        @NotNull(message = "{common.validation.field.required}")
        Integer productId,

        @NotNull(message = "{common.validation.field.required}")
        Integer materialId,

        @NotNull(message = "{common.validation.field.required}")
        BigDecimal quantity

) {}
