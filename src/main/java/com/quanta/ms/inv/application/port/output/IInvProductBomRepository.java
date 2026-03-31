package com.quanta.ms.inv.application.port.output;

import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvProductBom;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IInvProductBomRepository {
    Mono<InvProductBom> findById(Integer id);
    Mono<List<InvProductBom>> findAllByRecordStateIn(List<String> recordStates);
    Mono<InvProductBom> findByIdAndRecordStateIn(Integer id, List<String> recordStates);
    Mono<InvProductBom> save(InvProductBom entity);
    Mono<InvProductBom> update(InvProductBom entity);
    Mono<Void> deleteById(Integer id);
}
