package com.quanta.ms.inv.infrastructure.persistence.db.repository.interfaces;

import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvWarehouse;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

@Repository
public interface ISpringDataInvWarehouseRepository extends ReactiveCrudRepository<InvWarehouse, Integer> {

    Flux<InvWarehouse> findAllByRecordStateIn(Collection<String> recordStates);

    Mono<InvWarehouse> findByIdAndRecordStateIn(Integer id, Collection<String> recordStates);
}
