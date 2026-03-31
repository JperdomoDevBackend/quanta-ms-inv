package com.quanta.ms.inv.application.port.output;

import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvUserInventoryRules;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IInvUserInventoryRulesRepository {
    Mono<InvUserInventoryRules> findById(Integer id);
    Mono<List<InvUserInventoryRules>> findAllByRecordStateIn(List<String> recordStates);
    Mono<InvUserInventoryRules> findByIdAndRecordStateIn(Integer id, List<String> recordStates);
    Mono<InvUserInventoryRules> save(InvUserInventoryRules entity);
    Mono<InvUserInventoryRules> update(InvUserInventoryRules entity);
    Mono<Void> deleteById(Integer id);
}
