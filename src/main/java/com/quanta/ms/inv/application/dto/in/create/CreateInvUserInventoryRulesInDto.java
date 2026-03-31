package com.quanta.ms.inv.application.dto.in.create;

import jakarta.validation.constraints.NotNull;

public record CreateInvUserInventoryRulesInDto(

        @NotNull(message = "{common.validation.field.required}")
        Integer userId,

        @NotNull(message = "{common.validation.field.required}")
        Integer productId,

        Integer minStockOverride,
        Integer maxStockOverride,
        Integer economicOrderQuantityOverride,
        Integer restockTimeDaysOverride

) {}
