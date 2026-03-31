package com.quanta.ms.inv.application.port.interactor;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.ms.inv.application.dto.in.create.CreateInvUserInventoryRulesInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvUserInventoryRulesInDto;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvUserInventoryRules;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IInvUserInventoryRulesService {
    Mono<InvUserInventoryRules> save(CreateInvUserInventoryRulesInDto dto);
    Mono<InvUserInventoryRules> update(UpdateInvUserInventoryRulesInDto dto);
    Mono<Void> deleteById(Integer id);
    Mono<List<InvUserInventoryRules>> findAllByRecordStateIn(List<String> recordStates);
    Mono<InvUserInventoryRules> findByIdAndRecordStateIn(Integer id, List<String> recordStates);
    Mono<Void> updateRecordState(Integer id, RecordStateEnum recordStateEnum);
}
