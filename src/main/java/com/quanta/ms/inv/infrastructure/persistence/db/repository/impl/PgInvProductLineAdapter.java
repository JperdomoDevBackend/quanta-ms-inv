package com.quanta.ms.inv.infrastructure.persistence.db.repository.impl;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.ms.inv.application.port.output.IInvProductLineRepository;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvProductLine;
import com.quanta.ms.inv.infrastructure.persistence.db.repository.interfaces.ISpringDataInvProductLineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class PgInvProductLineAdapter implements IInvProductLineRepository {

    private final ISpringDataInvProductLineRepository springDataRepo;

    @Override
    public Mono<InvProductLine> findById(Integer id) {
        return springDataRepo.findById(id);
    }

    @Override
    public Mono<List<InvProductLine>> findAllByRecordStateIn(List<String> recordStates) {
        return springDataRepo.findAllByRecordStateIn(recordStates).collectList();
    }

    @Override
    public Mono<InvProductLine> findByIdAndRecordStateIn(Integer id, List<String> recordStates) {
        return springDataRepo.findByIdAndRecordStateIn(id, recordStates);
    }

    @Override
    public Mono<InvProductLine> save(InvProductLine entity) {
        return springDataRepo.save(entity);
    }

    @Override
    public Mono<InvProductLine> update(InvProductLine entity) {
        return springDataRepo.save(entity);
    }

    @Override
    public Mono<Void> deleteById(Integer id) {
        return springDataRepo.findById(id)
                .flatMap(e -> {
                    e.setRecordState(RecordStateEnum.DELETED.getValue());
                    return springDataRepo.save(e);
                })
                .then();
    }
}
