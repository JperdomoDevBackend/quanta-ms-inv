package com.quanta.ms.inv.infrastructure.persistence.db.repository.interfaces;

import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvProductLine;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

@Repository
public interface ISpringDataInvProductLineRepository extends ReactiveCrudRepository<InvProductLine, Integer> {

    Flux<InvProductLine> findAllByRecordStateIn(Collection<String> recordStates);

    Mono<InvProductLine> findByIdAndRecordStateIn(Integer id, Collection<String> recordStates);
}
