package com.quanta.ms.inv.application.port.interactor;

import com.quanta.ms.inv.application.dto.in.putaway.RequestInvPutAwayDocInDto;
import com.quanta.ms.inv.application.dto.out.InvPutAwayDocOutDto;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IInvPutAwayDocService {
    Mono<List<InvPutAwayDocOutDto>> findAllByRefTypeAndRefIdInAndRecordStateIn(RequestInvPutAwayDocInDto dto);
}
