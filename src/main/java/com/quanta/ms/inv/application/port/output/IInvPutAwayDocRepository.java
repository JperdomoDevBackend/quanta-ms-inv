package com.quanta.ms.inv.application.port.output;

import com.quanta.domain.reference.enums.common.CommonRecordStateEnum;
import com.quanta.domain.reference.enums.inv.InvPutAwayRefTypeEnum;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvPutawayDoc;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IInvPutAwayDocRepository {
    Mono<InvPutawayDoc> findById(Integer id);
    Mono<InvPutawayDoc> save(InvPutawayDoc entity);
    Mono<InvPutawayDoc> update(InvPutawayDoc entity);
    Mono<InvPutawayDoc> findByRefTypeAndRefIdAndRecordState(InvPutAwayRefTypeEnum refType, Integer refId, String recordState);
    Mono<List<InvPutawayDoc>> findAllByRefTypeAndRefIdInAndRecordStateIn(InvPutAwayRefTypeEnum refType, List<Integer> refIds, List<CommonRecordStateEnum> recordStates);
}
