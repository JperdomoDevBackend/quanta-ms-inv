package com.quanta.ms.inv.infrastructure.persistence.db.repository.interfaces;

import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvUserInventoryRules;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

@Repository
public interface ISpringDataInvUserInventoryRulesRepository extends ReactiveCrudRepository<InvUserInventoryRules, Integer> {

    Flux<InvUserInventoryRules> findAllByRecordStateIn(Collection<String> recordStates);

    Mono<InvUserInventoryRules> findByIdAndRecordStateIn(Integer id, Collection<String> recordStates);
}
