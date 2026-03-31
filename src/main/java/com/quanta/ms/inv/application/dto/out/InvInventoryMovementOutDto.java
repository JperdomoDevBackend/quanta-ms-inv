package com.quanta.ms.inv.application.dto.out;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record InvInventoryMovementOutDto(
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
