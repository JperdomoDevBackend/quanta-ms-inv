package com.quanta.ms.inv.application.port.output;

import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvPutawayLine;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IInvPutAwayLineRepository {
    Mono<InvPutawayLine> findById(Integer id);
    Mono<InvPutawayLine> save(InvPutawayLine entity);
    Mono<InvPutawayLine> update(InvPutawayLine entity);
    Mono<List<InvPutawayLine>> findAllByPutawayDocIdAndRecordStateIn(Integer putawayDocId, List<String> recordStates);
    Mono<InvPutawayLine> findByPutawayDocIdAndProductIdAndRecordState(Integer putawayDocId, Integer productId, String recordState);
}
