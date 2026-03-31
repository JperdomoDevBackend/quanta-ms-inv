package com.quanta.ms.inv.application.dto.out;

import java.math.BigDecimal;
import java.util.List;

public record InvInventoryProductPositionsOutDto(
        Integer productId,
        String productCode,
        String productName,
        BigDecimal estimatedUnitPrice,
        List<InvInventoryPositionsOutDto> items
) {}
