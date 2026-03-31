package com.quanta.ms.inv.application.dto.in;

import com.quanta.domain.reference.enums.common.CommonRecordStateEnum;

import java.util.List;

public record FindAvailablePositionsInDto(
        List<Integer> productIds,
        Integer warehouseId,
        List<CommonRecordStateEnum> recordStates
) {}
