package com.quanta.ms.inv.application.port.output;

import com.quanta.ms.inv.application.dto.out.InvLocationWarehouseOutDto;
import com.quanta.ms.inv.application.dto.out.InvLocationWarehouseStockOutDto;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvLocation;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IInvLocationRepository {
    Mono<InvLocation> findById(Integer id);
    Mono<List<InvLocation>> findAllByRecordStateIn(List<String> recordStates);
    Mono<InvLocation> findByIdAndRecordStateIn(Integer id, List<String> recordStates);
    Mono<InvLocation> save(InvLocation entity);
    Mono<InvLocation> update(InvLocation entity);
    Mono<Void> deleteById(Integer id);
    Mono<List<InvLocationWarehouseOutDto>> findAllLocationWarehousesActive(List<String> recordStates);
    Mono<List<InvLocationWarehouseStockOutDto>> findLocationWarehouseStockAvailableByProduct(Integer productId);
    Mono<List<InvLocationWarehouseStockOutDto>> findLocationWarehouseStockAvailableByProductAndWarehouse(Integer productId, Integer warehouseId);
}
