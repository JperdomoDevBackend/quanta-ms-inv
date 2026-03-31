package com.quanta.ms.inv.application.port.interactor;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.domain.reference.enums.common.CommonRecordStateEnum;
import com.quanta.ms.inv.application.dto.in.FindAvailablePositionsInDto;
import com.quanta.ms.inv.application.dto.in.command.InvInventoryMoveBatchInDto;
import com.quanta.ms.inv.application.dto.in.create.CreateInvInventoryInDto;
import com.quanta.ms.inv.application.dto.in.putaway.ApplyPutawayBatchInDto;
import com.quanta.ms.inv.application.dto.in.putaway.ApplyPutawayLineInDto;
import com.quanta.ms.inv.application.dto.in.putaway.ApplyReceivePutawayInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvInventoryInDto;
import com.quanta.ms.inv.application.dto.out.InvInventoryAvailablePositionOutDto;
import com.quanta.ms.inv.application.dto.out.InvInventoryProductPositionsOutDto;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvInventory;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IInvInventoryService {
    Mono<InvInventory> save(CreateInvInventoryInDto dto);
    Mono<InvInventory> update(UpdateInvInventoryInDto dto);
    Mono<Void> deleteById(Integer id);
    Mono<List<InvInventory>> findAllByRecordStateIn(List<String> recordStates);
    Mono<InvInventory> findByIdAndRecordStateIn(Integer id, List<String> recordStates);
    Mono<Void> updateRecordState(Integer id, RecordStateEnum recordStateEnum);
    Mono<InvInventoryProductPositionsOutDto> findProductPositionQtyByProductIdAndRecordStateIn(Integer productId, List<CommonRecordStateEnum> recordStates);
    Mono<Void> moveBatch(InvInventoryMoveBatchInDto dto);
    Mono<Void> applyPutAwayLine(ApplyPutawayLineInDto dto);
    Mono<Void> applyPutAwayBatch(ApplyPutawayBatchInDto dto);
    Mono<Void> receivePutawayLine(ApplyReceivePutawayInDto dto);
    Mono<List<InvInventoryAvailablePositionOutDto>> findAvailablePositions(FindAvailablePositionsInDto dto);
}
