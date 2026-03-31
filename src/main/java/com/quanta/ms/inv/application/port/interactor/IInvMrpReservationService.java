package com.quanta.ms.inv.application.port.interactor;

import com.quanta.ms.inv.application.dto.in.mrpreservation.*;
import com.quanta.ms.inv.application.dto.out.MrpReservationLineOutDto;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IInvMrpReservationService {
    Mono<List<MrpReservationLineOutDto>> upsertLines(UpsertMrpReservationLinesInDto dto);
    Mono<List<MrpReservationLineOutDto>> getLines(MrpReservationKeyInDto dto);
    Mono<List<MrpReservationLineOutDto>> releaseOpen(ReleaseMrpReservationInDto dto);
    Mono<List<MrpReservationLineOutDto>> consumeForProduction(ConsumeMrpReservationInDto dto);
}
