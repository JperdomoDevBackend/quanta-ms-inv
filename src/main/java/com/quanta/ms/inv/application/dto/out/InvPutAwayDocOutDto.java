package com.quanta.ms.inv.application.dto.out;

import java.util.List;

public record InvPutAwayDocOutDto(
        Integer id,
        String refType,
        Integer refId,
        String refCode,
        String notes,
        String status,
        Integer stagingWarehouseId,
        Integer stagingLocationId,
        List<InvPutAwayLineOutDto> lines
) {}
