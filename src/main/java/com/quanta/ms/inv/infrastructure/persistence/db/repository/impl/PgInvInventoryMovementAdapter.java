package com.quanta.ms.inv.infrastructure.persistence.db.repository.impl;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.ms.inv.application.port.output.IInvInventoryMovementRepository;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvInventoryMovement;
import com.quanta.ms.inv.infrastructure.persistence.db.repository.interfaces.ISpringDataInvInventoryMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class PgInvInventoryMovementAdapter implements IInvInventoryMovementRepository {

    private final ISpringDataInvInventoryMovementRepository springDataRepo;

    @Override
    public Mono<InvInventoryMovement> findById(Integer id) {
        return springDataRepo.findById(id);
    }

    @Override
    public Mono<List<InvInventoryMovement>> findAllByRecordStateIn(List<String> recordStates) {
        return springDataRepo.findAllByRecordStateIn(recordStates).collectList();
    }

    @Override
    public Mono<InvInventoryMovement> findByIdAndRecordStateIn(Integer id, List<String> recordStates) {
        return springDataRepo.findByIdAndRecordStateIn(id, recordStates);
    }

    @Override
    public Mono<InvInventoryMovement> save(InvInventoryMovement entity) {
        return springDataRepo.save(entity);
    }

    @Override
    public Mono<InvInventoryMovement> update(InvInventoryMovement entity) {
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
