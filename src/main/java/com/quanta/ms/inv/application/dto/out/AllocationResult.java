package com.quanta.ms.inv.application.dto.out;

import java.util.List;

public record AllocationResult(
        List<InventoryLineOutDto> allocatedLines,
        List<InventoryMissingLineOutDto> missingLines
) {}
