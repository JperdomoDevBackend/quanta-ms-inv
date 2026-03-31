package com.quanta.ms.inv.infrastructure.persistence.db.repository.interfaces;

import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvProductBom;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

@Repository
public interface ISpringDataInvProductBomRepository extends ReactiveCrudRepository<InvProductBom, Integer> {

    Flux<InvProductBom> findAllByRecordStateIn(Collection<String> recordStates);

    Mono<InvProductBom> findByIdAndRecordStateIn(Integer id, Collection<String> recordStates);
}
