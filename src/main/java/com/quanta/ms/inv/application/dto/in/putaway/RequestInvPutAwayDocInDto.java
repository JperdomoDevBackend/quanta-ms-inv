package com.quanta.ms.inv.application.dto.in.putaway;

import com.quanta.domain.reference.enums.common.CommonRecordStateEnum;
import com.quanta.domain.reference.enums.inv.InvPutAwayRefTypeEnum;

import java.util.List;

public record RequestInvPutAwayDocInDto(
        InvPutAwayRefTypeEnum refTypeEnum,
        List<Integer> refIds,
        List<CommonRecordStateEnum> recordStates
) {}
