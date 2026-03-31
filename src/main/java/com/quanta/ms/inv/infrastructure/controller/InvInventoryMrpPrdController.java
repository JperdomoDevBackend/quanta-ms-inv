package com.quanta.ms.inv.infrastructure.controller;

import com.quanta.common.response.ApiResponseFactory;
import com.quanta.common.response.ApiResponseOut;
import com.quanta.ms.inv.application.dto.in.mrp.*;
import com.quanta.ms.inv.application.dto.out.AllocationResult;
import com.quanta.ms.inv.application.dto.out.InventoryLineOutDto;
import com.quanta.ms.inv.application.port.input.IInvInventoryMrpPrdApi;
import com.quanta.ms.inv.application.port.interactor.IInventoryMrpPrdService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inv/mrp/prd")
@RequiredArgsConstructor
public class InvInventoryMrpPrdController implements IInvInventoryMrpPrdApi {

    private final IInventoryMrpPrdService service;

    @Override
    public Mono<ResponseEntity<ApiResponseOut<AllocationResult>>> validateMaterials(
            MrpPrdTaskValidateMaterialsInDto dto) {
        return service.onProductionTaskStartValidateMaterials(dto)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<List<InventoryLineOutDto>>>> consumeMaterials(
            MrpPrdTaskConsumeMaterialsInDto dto) {
        return service.onProductionTaskStartConsumeMaterials(dto)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> returnMaterials(
            MrpPrdTaskCancelledReturnMaterialsInDto dto) {
        return service.onProductionTaskCancelledReturnMaterials(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> receiveFinishedGoods(
            MrpPrdReceiveFinishedGoodsInDto dto) {
        return service.onProductionOrderFinishedReceiveFinishedGoods(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }
}
