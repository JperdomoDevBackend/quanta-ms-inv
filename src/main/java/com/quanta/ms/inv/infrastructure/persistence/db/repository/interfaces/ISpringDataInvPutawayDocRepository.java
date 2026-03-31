package com.quanta.ms.inv.infrastructure.persistence.db.repository.interfaces;

import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvPutawayDoc;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

@Repository
public interface ISpringDataInvPutawayDocRepository extends ReactiveCrudRepository<InvPutawayDoc, Integer> {

    Flux<InvPutawayDoc> findAllByRecordStateIn(Collection<String> recordStates);

    Mono<InvPutawayDoc> findByIdAndRecordStateIn(Integer id, Collection<String> recordStates);

    Mono<InvPutawayDoc> findByRefTypeAndRefIdAndRecordState(String refType, Integer refId, String recordState);

    Flux<InvPutawayDoc> findAllByRefTypeAndRefIdInAndRecordStateIn(
            String refType,
            Collection<Integer> refIds,
            Collection<String> recordStates
    );
}
