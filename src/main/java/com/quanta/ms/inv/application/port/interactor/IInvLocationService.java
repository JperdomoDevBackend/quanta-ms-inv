package com.quanta.ms.inv.application.port.interactor;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.domain.reference.enums.common.CommonRecordStateEnum;
import com.quanta.ms.inv.application.dto.in.create.CreateInvLocationInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvLocationInDto;
import com.quanta.ms.inv.application.dto.out.InvLocationWarehouseOutDto;
import com.quanta.ms.inv.application.dto.out.InvLocationWarehouseStockOutDto;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvLocation;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IInvLocationService {
    Mono<InvLocation> save(CreateInvLocationInDto dto);
    Mono<InvLocation> update(UpdateInvLocationInDto dto);
    Mono<Void> deleteById(Integer id);
    Mono<List<InvLocation>> findAllByRecordStateIn(List<String> recordStates);
    Mono<InvLocation> findByIdAndRecordStateIn(Integer id, List<String> recordStates);
    Mono<Void> updateRecordState(Integer id, RecordStateEnum recordStateEnum);
    Mono<List<InvLocationWarehouseOutDto>> findAllLocationWarehousesActive(List<CommonRecordStateEnum> recordStates);
    Mono<List<InvLocationWarehouseStockOutDto>> findLocationByProduct(Integer productId);
    Mono<List<InvLocationWarehouseStockOutDto>> findLocationByProductAndWarehouse(Integer productId, Integer warehouseId);
}
