package com.quanta.ms.inv.application.port.output;

import com.quanta.domain.reference.enums.common.CommonRecordStateEnum;
import com.quanta.ms.inv.application.dto.in.FindAvailablePositionsInDto;
import com.quanta.ms.inv.application.dto.out.InvInventoryAvailablePositionOutDto;
import com.quanta.ms.inv.application.dto.out.InvInventoryProductPositionsOutDto;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvInventory;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IInvInventoryRepository {
    Mono<InvInventory> findById(Integer id);
    Mono<List<InvInventory>> findAllByRecordStateIn(List<String> recordStates);
    Mono<InvInventory> findByIdAndRecordStateIn(Integer id, List<String> recordStates);
    Mono<InvInventory> save(InvInventory entity);
    Mono<InvInventory> update(InvInventory entity);
    Mono<Void> deleteById(Integer id);
    Mono<InvInventory> findActiveForUpdate(Integer productId, Integer warehouseId, Integer locationId);
    Mono<InvInventoryProductPositionsOutDto> findProductPositionQtyByProductIdAndRecordStateIn(Integer productId, List<CommonRecordStateEnum> recordStates);
    Mono<List<InvInventoryAvailablePositionOutDto>> findAvailablePositionsByProductIds(FindAvailablePositionsInDto dto);
    Mono<List<InvInventory>> findAllByProductIdAndRecordState(Integer productId, String recordState);
    Mono<InvInventory> saveOrUpdate(InvInventory entity);
}
