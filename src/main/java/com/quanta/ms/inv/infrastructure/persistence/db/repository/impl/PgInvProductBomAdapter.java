package com.quanta.ms.inv.infrastructure.persistence.db.repository.impl;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.ms.inv.application.port.output.IInvProductBomRepository;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvProductBom;
import com.quanta.ms.inv.infrastructure.persistence.db.repository.interfaces.ISpringDataInvProductBomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class PgInvProductBomAdapter implements IInvProductBomRepository {

    private final ISpringDataInvProductBomRepository springDataRepo;

    @Override
    public Mono<InvProductBom> findById(Integer id) {
        return springDataRepo.findById(id);
    }

    @Override
    public Mono<List<InvProductBom>> findAllByRecordStateIn(List<String> recordStates) {
        return springDataRepo.findAllByRecordStateIn(recordStates).collectList();
    }

    @Override
    public Mono<InvProductBom> findByIdAndRecordStateIn(Integer id, List<String> recordStates) {
        return springDataRepo.findByIdAndRecordStateIn(id, recordStates);
    }

    @Override
    public Mono<InvProductBom> save(InvProductBom entity) {
        return springDataRepo.save(entity);
    }

    @Override
    public Mono<InvProductBom> update(InvProductBom entity) {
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
