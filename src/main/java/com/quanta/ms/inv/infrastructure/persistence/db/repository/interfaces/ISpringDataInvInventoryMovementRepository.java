package com.quanta.ms.inv.infrastructure.persistence.db.repository.interfaces;

import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvInventoryMovement;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

@Repository
public interface ISpringDataInvInventoryMovementRepository extends ReactiveCrudRepository<InvInventoryMovement, Integer> {

    Flux<InvInventoryMovement> findAllByRecordStateIn(Collection<String> recordStates);

    Mono<InvInventoryMovement> findByIdAndRecordStateIn(Integer id, Collection<String> recordStates);
}