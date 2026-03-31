package com.quanta.ms.inv.infrastructure.persistence.db.repository.interfaces;

import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvLocation;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

@Repository
public interface ISpringDataInvLocationRepository extends ReactiveCrudRepository<InvLocation, Integer> {

    Flux<InvLocation> findAllByRecordStateIn(Collection<String> recordStates);

    Mono<InvLocation> findByIdAndRecordStateIn(Integer id, Collection<String> recordStates);
}
