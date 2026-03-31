package com.quanta.ms.inv.infrastructure.persistence.db.repository.interfaces;

import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvPutawayLine;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

@Repository
public interface ISpringDataInvPutawayLineRepository extends ReactiveCrudRepository<InvPutawayLine, Integer> {

    Flux<InvPutawayLine> findAllByRecordStateIn(Collection<String> recordStates);

    Mono<InvPutawayLine> findByIdAndRecordStateIn(Integer id, Collection<String> recordStates);

    Mono<InvPutawayLine> findByPutawayDocIdAndProductIdAndRecordState(
            Integer putawayDocId, Integer productId, String recordState
    );

    Flux<InvPutawayLine> findAllByPutawayDocIdAndRecordStateIn(
            Integer putawayDocId, Collection<String> recordStates
    );
}
