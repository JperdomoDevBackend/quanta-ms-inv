package com.quanta.ms.inv.application.port.interactor;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.ms.inv.application.dto.in.create.CreateInvInventoryMovementInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvInventoryMovementInDto;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvInventoryMovement;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IInvInventoryMovementService {
    Mono<InvInventoryMovement> save(CreateInvInventoryMovementInDto dto);
    Mono<InvInventoryMovement> update(UpdateInvInventoryMovementInDto dto);
    Mono<Void> deleteById(Integer id);
    Mono<List<InvInventoryMovement>> findAllByRecordStateIn(List<String> recordStates);
    Mono<InvInventoryMovement> findByIdAndRecordStateIn(Integer id, List<String> recordStates);
    Mono<Void> updateRecordState(Integer id, RecordStateEnum recordStateEnum);
}
