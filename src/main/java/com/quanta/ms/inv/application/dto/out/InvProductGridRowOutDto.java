package com.quanta.ms.inv.application.dto.out;

import java.math.BigDecimal;

public record InvProductGridRowOutDto(
        Integer id,
        Integer baseProductId,
        String code,
        String name,
        String description,
        String type,
        String unit,
        String currency,
        BigDecimal estimatedUnitPrice,
        String valueEstimatedPrice,
        Integer locationId,
        String defaultLocation,
        Boolean isActive,
        Boolean isVariant,
        BigDecimal quantity,
        BigDecimal availableQuantity,
        BigDecimal committedQuantity,
        BigDecimal inTransitQuantity,
        BigDecimal minStock,
        BigDecimal maxStock,
        String valuationMethod,
        String productionModel,
        Integer productLineId,
        BigDecimal economicOrderQuantity
) {}
