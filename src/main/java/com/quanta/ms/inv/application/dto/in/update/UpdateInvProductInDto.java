package com.quanta.ms.inv.application.dto.in.update;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.quanta.domain.reference.enums.inv.InvCurrencyEnum;
import com.quanta.domain.reference.enums.inv.InvTypeProductEnum;
import com.quanta.domain.reference.enums.inv.InvValuationMethodEnum;
import com.quanta.domain.reference.enums.prd.PrdProductionModelEnum;

import java.math.BigDecimal;

public record UpdateInvProductInDto(
        Integer id,
        Integer baseProductId,
        String code,
        String name,
        String description,
        String unit,
        BigDecimal estimatedUnitPrice,
        Integer locationId,
        @JsonProperty("currency") InvCurrencyEnum currencyEnum,
        Boolean isActive,
        Boolean isVariant,
        BigDecimal quantity,
        BigDecimal availableQuantity,
        BigDecimal committedQuantity,
        BigDecimal inTransitQuantity,
        BigDecimal minStock,
        BigDecimal maxStock,
        @JsonProperty("productionModel") PrdProductionModelEnum productionModelEnum,
        Integer productLineId,
        BigDecimal economicOrderQuantity,
        @JsonProperty("type") InvTypeProductEnum typeProductEnum,
        @JsonProperty("valuationMethod") InvValuationMethodEnum valuationMethodEnum
) {}
