package com.quanta.ms.inv.application.dto.out;

import com.quanta.domain.reference.enums.inv.InvCurrencyEnum;
import com.quanta.domain.reference.enums.inv.InvTypeProductEnum;
import com.quanta.domain.reference.enums.inv.InvValuationMethodEnum;
import com.quanta.domain.reference.enums.prd.PrdProductionModelEnum;

import java.math.BigDecimal;

public record InvProductOutDto(
        Integer id,
        Integer baseProductId,
        String code,
        String name,
        String description,
        String unit,
        BigDecimal estimatedUnitPrice,
        Integer locationId,
        InvCurrencyEnum currencyEnum,
        Boolean isActive,
        Boolean isVariant,
        BigDecimal quantity,
        BigDecimal availableQuantity,
        BigDecimal committedQuantity,
        BigDecimal inTransitQuantity,
        BigDecimal minStock,
        BigDecimal maxStock,
        PrdProductionModelEnum productionModelEnum,
        Integer productLineId,
        BigDecimal economicOrderQuantity,
        InvTypeProductEnum typeProductEnum,
        InvValuationMethodEnum valuationMethodEnum
) {}
