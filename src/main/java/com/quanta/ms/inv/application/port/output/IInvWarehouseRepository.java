package com.quanta.ms.inv.application.port.output;

import com.quanta.ms.inv.application.dto.out.InvWarehouseAvailableOutDto;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvWarehouse;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IInvWarehouseRepository {
    Mono<InvWarehouse> findById(Integer id);
    Mono<List<InvWarehouse>> findAllByRecordStateIn(List<String> recordStates);
    Mono<InvWarehouse> findByIdAndRecordStateIn(Integer id, List<String> recordStates);
    Mono<InvWarehouse> save(InvWarehouse entity);
    Mono<InvWarehouse> update(InvWarehouse entity);
    Mono<Void> deleteById(Integer id);
    Mono<InvWarehouseAvailableOutDto> findWarehousesAvailableByProduct(Integer materialProductId);
}
