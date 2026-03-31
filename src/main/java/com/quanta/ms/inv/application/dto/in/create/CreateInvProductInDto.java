package com.quanta.ms.inv.application.dto.in.create;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.quanta.domain.reference.enums.inv.InvCurrencyEnum;
import com.quanta.domain.reference.enums.inv.InvTypeProductEnum;
import com.quanta.domain.reference.enums.inv.InvValuationMethodEnum;
import com.quanta.domain.reference.enums.prd.PrdProductionModelEnum;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateInvProductInDto(

        Integer baseProductId,

        @NotNull(message = "{common.validation.field.required}")
        @Size(max = 100, message = "{common.validation.field.name.size}")
        String code,

        @NotNull(message = "{common.validation.field.required}")
        @Size(max = 255, message = "{common.validation.field.name.size}")
        String name,

        @Size(max = 500, message = "{common.validation.field.name.size}")
        String description,

        @NotNull(message = "{common.validation.field.required}")
        @Size(max = 50, message = "{common.validation.field.name.size}")
        String unit,

        BigDecimal estimatedUnitPrice,
        Integer locationId,

        @JsonProperty("currency") InvCurrencyEnum currencyEnum,

        @NotNull(message = "{common.validation.field.required}")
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

        @NotNull(message = "{common.validation.field.required}")
        @JsonProperty("type") InvTypeProductEnum typeProductEnum,

        @JsonProperty("valuationMethod") InvValuationMethodEnum valuationMethodEnum

) {}
