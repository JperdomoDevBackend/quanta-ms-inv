package com.quanta.ms.inv.application.dto.in.update;

public record UpdateInvUserInventoryRulesInDto(
        Integer id,
        Integer userId,
        Integer productId,
        Integer minStockOverride,
        Integer maxStockOverride,
        Integer economicOrderQuantityOverride,
        Integer restockTimeDaysOverride
) {}
