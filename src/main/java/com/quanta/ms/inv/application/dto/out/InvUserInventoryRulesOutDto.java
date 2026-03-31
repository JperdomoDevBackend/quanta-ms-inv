package com.quanta.ms.inv.application.dto.out;

public record InvUserInventoryRulesOutDto(
        Integer id,
        Integer userId,
        Integer productId,
        Integer minStockOverride,
        Integer maxStockOverride,
        Integer economicOrderQuantityOverride,
        Integer restockTimeDaysOverride
) {}
