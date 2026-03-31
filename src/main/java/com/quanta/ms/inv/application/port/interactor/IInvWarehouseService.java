package com.quanta.ms.inv.application.port.interactor;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.ms.inv.application.dto.in.create.CreateInvWarehouseInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvWarehouseInDto;
import com.quanta.ms.inv.application.dto.out.InvWarehouseAvailableOutDto;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvWarehouse;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IInvWarehouseService {
    Mono<InvWarehouse> save(CreateInvWarehouseInDto dto);
    Mono<InvWarehouse> update(UpdateInvWarehouseInDto dto);
    Mono<Void> deleteById(Integer id);
    Mono<List<InvWarehouse>> findAllByRecordStateIn(List<String> recordStates);
    Mono<InvWarehouse> findByIdAndRecordStateIn(Integer id, List<String> recordStates);
    Mono<Void> updateRecordState(Integer id, RecordStateEnum recordStateEnum);
    Mono<InvWarehouseAvailableOutDto> findWarehousesAvailableByProduct(Integer materialProductId);
}
