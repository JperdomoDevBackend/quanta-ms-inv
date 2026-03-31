package com.quanta.ms.inv.application.dto.in.mrpreservation;

import java.util.List;

public record ConsumeMrpReservationInDto(
        String refType,
        Integer refId,
        List<MrpReservationLineInDto> demands,
        String user
) {}
