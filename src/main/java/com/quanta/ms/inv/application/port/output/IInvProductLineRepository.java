package com.quanta.ms.inv.application.port.output;

import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvProductLine;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IInvProductLineRepository {
    Mono<InvProductLine> findById(Integer id);
    Mono<List<InvProductLine>> findAllByRecordStateIn(List<String> recordStates);
    Mono<InvProductLine> findByIdAndRecordStateIn(Integer id, List<String> recordStates);
    Mono<InvProductLine> save(InvProductLine entity);
    Mono<InvProductLine> update(InvProductLine entity);
    Mono<Void> deleteById(Integer id);
}
