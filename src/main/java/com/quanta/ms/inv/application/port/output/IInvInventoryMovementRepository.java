package com.quanta.ms.inv.application.port.output;

import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvInventoryMovement;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IInvInventoryMovementRepository {
    Mono<InvInventoryMovement> findById(Integer id);
    Mono<List<InvInventoryMovement>> findAllByRecordStateIn(List<String> recordStates);
    Mono<InvInventoryMovement> findByIdAndRecordStateIn(Integer id, List<String> recordStates);
    Mono<InvInventoryMovement> save(InvInventoryMovement entity);
    Mono<InvInventoryMovement> update(InvInventoryMovement entity);
    Mono<Void> deleteById(Integer id);
}
