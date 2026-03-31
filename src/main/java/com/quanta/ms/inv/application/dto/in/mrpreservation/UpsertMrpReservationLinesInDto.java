package com.quanta.ms.inv.application.dto.in.mrpreservation;

import java.util.List;

public record UpsertMrpReservationLinesInDto(
        String refType,
        Integer refId,
        List<MrpReservationLineInDto> lines,
        String user
) {}
