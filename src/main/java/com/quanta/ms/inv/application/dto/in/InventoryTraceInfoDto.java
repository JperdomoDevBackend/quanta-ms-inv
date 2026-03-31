package com.quanta.ms.inv.application.dto.in;

import java.time.LocalDateTime;

public record InventoryTraceInfoDto(
        String lotNumber,
        String serialNumber,
        LocalDateTime expirationDate
) {}
