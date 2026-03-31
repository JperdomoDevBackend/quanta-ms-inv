package com.quanta.ms.inv.infrastructure.persistence.db.repository.impl;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.domain.reference.enums.common.CommonRecordStateEnum;
import com.quanta.domain.reference.enums.inv.InvPutAwayRefTypeEnum;
import com.quanta.ms.inv.application.port.output.IInvPutAwayDocRepository;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvPutawayDoc;
import com.quanta.ms.inv.infrastructure.persistence.db.repository.interfaces.ISpringDataInvPutawayDocRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class PgInvPutawayDocAdapter implements IInvPutAwayDocRepository {

    private final ISpringDataInvPutawayDocRepository springDataRepo;

    @Override
    public Mono<InvPutawayDoc> findById(Integer id) {
        return springDataRepo.findById(id);
    }

    @Override
    public Mono<InvPutawayDoc> save(InvPutawayDoc entity) {
        return springDataRepo.save(entity);
    }

    @Override
    public Mono<InvPutawayDoc> update(InvPutawayDoc entity) {
        return springDataRepo.save(entity);
    }

    @Override
    public Mono<InvPutawayDoc> findByRefTypeAndRefIdAndRecordState(
            InvPutAwayRefTypeEnum refType, Integer refId, String recordState) {
        return springDataRepo.findByRefTypeAndRefIdAndRecordState(refType.name(), refId, recordState);
    }

    @Override
    public Mono<List<InvPutawayDoc>> findAllByRefTypeAndRefIdInAndRecordStateIn(
            InvPutAwayRefTypeEnum refType, List<Integer> refIds, List<CommonRecordStateEnum> recordStates) {
        List<String> states = recordStates.stream()
                .map(CommonRecordStateEnum::name)
                .collect(Collectors.toList());
        return springDataRepo.findAllByRefTypeAndRefIdInAndRecordStateIn(refType.name(), refIds, states)
                .collectList();
    }
}
