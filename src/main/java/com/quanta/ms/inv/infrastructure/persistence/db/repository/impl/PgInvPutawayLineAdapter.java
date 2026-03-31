package com.quanta.ms.inv.infrastructure.persistence.db.repository.impl;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.ms.inv.application.port.output.IInvPutAwayLineRepository;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvPutawayLine;
import com.quanta.ms.inv.infrastructure.persistence.db.repository.interfaces.ISpringDataInvPutawayLineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class PgInvPutawayLineAdapter implements IInvPutAwayLineRepository {

    private final ISpringDataInvPutawayLineRepository springDataRepo;

    @Override
    public Mono<InvPutawayLine> findById(Integer id) {
        return springDataRepo.findById(id);
    }

    @Override
    public Mono<InvPutawayLine> save(InvPutawayLine entity) {
        return springDataRepo.save(entity);
    }

    @Override
    public Mono<InvPutawayLine> update(InvPutawayLine entity) {
        return springDataRepo.save(entity);
    }

    @Override
    public Mono<List<InvPutawayLine>> findAllByPutawayDocIdAndRecordStateIn(
            Integer putawayDocId, List<String> recordStates) {
        return springDataRepo.findAllByPutawayDocIdAndRecordStateIn(putawayDocId, recordStates).collectList();
    }

    @Override
    public Mono<InvPutawayLine> findByPutawayDocIdAndProductIdAndRecordState(
            Integer putawayDocId, Integer productId, String recordState) {
        return springDataRepo.findByPutawayDocIdAndProductIdAndRecordState(putawayDocId, productId, recordState);
    }
}
