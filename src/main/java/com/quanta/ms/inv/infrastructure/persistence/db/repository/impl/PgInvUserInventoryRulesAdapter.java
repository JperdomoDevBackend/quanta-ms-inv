package com.quanta.ms.inv.infrastructure.persistence.db.repository.impl;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.ms.inv.application.port.output.IInvUserInventoryRulesRepository;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvUserInventoryRules;
import com.quanta.ms.inv.infrastructure.persistence.db.repository.interfaces.ISpringDataInvUserInventoryRulesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class PgInvUserInventoryRulesAdapter implements IInvUserInventoryRulesRepository {

    private final ISpringDataInvUserInventoryRulesRepository springDataRepo;

    @Override
    public Mono<InvUserInventoryRules> findById(Integer id) {
        return springDataRepo.findById(id);
    }

    @Override
    public Mono<List<InvUserInventoryRules>> findAllByRecordStateIn(List<String> recordStates) {
        return springDataRepo.findAllByRecordStateIn(recordStates).collectList();
    }

    @Override
    public Mono<InvUserInventoryRules> findByIdAndRecordStateIn(Integer id, List<String> recordStates) {
        return springDataRepo.findByIdAndRecordStateIn(id, recordStates);
    }

    @Override
    public Mono<InvUserInventoryRules> save(InvUserInventoryRules entity) {
        return springDataRepo.save(entity);
    }

    @Override
    public Mono<InvUserInventoryRules> update(InvUserInventoryRules entity) {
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
