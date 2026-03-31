package com.quanta.ms.inv.application.port.interactor;

import com.quanta.ms.inv.application.dto.in.mrp.*;
import com.quanta.ms.inv.application.dto.out.AllocationResult;
import com.quanta.ms.inv.application.dto.out.InventoryLineOutDto;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IInventoryMrpPrdService {
    Mono<AllocationResult> onProductionTaskStartValidateMaterials(MrpPrdTaskValidateMaterialsInDto dto);
    Mono<List<InventoryLineOutDto>> onProductionTaskStartConsumeMaterials(MrpPrdTaskConsumeMaterialsInDto dto);
    Mono<Void> onProductionTaskCancelledReturnMaterials(MrpPrdTaskCancelledReturnMaterialsInDto dto);
    Mono<Void> onProductionOrderFinishedReceiveFinishedGoods(MrpPrdReceiveFinishedGoodsInDto dto);
}
