package com.quanta.ms.inv.application.dto.in.update;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record UpdateInvInventoryMovementInDto(
        Integer id,
        Integer inventoryId,
        String movementType,
        BigDecimal quantity,
        LocalDateTime movementDate,
        String reference,
        Integer destinationWarehouseId,
        String lotNumber,
        String serialNumber,
        LocalDate expirationDate
) {}
