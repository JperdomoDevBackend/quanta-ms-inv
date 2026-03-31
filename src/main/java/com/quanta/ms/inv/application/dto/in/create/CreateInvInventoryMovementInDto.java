package com.quanta.ms.inv.application.dto.in.create;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record CreateInvInventoryMovementInDto(

        @NotNull(message = "{common.validation.field.required}")
        Integer inventoryId,

        @NotNull(message = "{common.validation.field.required}")
        @Size(max = 50, message = "{common.validation.field.name.size}")
        String movementType,

        @NotNull(message = "{common.validation.field.required}")
        BigDecimal quantity,

        @NotNull(message = "{common.validation.field.required}")
        LocalDateTime movementDate,

        @Size(max = 255, message = "{common.validation.field.name.size}")
        String reference,

        Integer destinationWarehouseId,

        @Size(max = 100, message = "{common.validation.field.name.size}")
        String lotNumber,

        @Size(max = 100, message = "{common.validation.field.name.size}")
        String serialNumber,

        LocalDate expirationDate

) {}
