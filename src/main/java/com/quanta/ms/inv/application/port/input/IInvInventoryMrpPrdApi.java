package com.quanta.ms.inv.application.port.input;

import com.quanta.common.response.ApiResponseOut;
import com.quanta.ms.inv.application.dto.in.mrp.*;
import com.quanta.ms.inv.application.dto.out.AllocationResult;
import com.quanta.ms.inv.application.dto.out.InventoryLineOutDto;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RequestMapping("/api/v1/inv/mrp/prd")
public interface IInvInventoryMrpPrdApi {

    @PostMapping("/task/validate-materials")
    @Operation(tags = {"MRP Production"}, summary = "Validate materials availability for production task")
    Mono<ResponseEntity<ApiResponseOut<AllocationResult>>> validateMaterials(
            @RequestBody MrpPrdTaskValidateMaterialsInDto dto);

    @PostMapping("/task/consume-materials")
    @Operation(tags = {"MRP Production"}, summary = "Consume materials for production task")
    Mono<ResponseEntity<ApiResponseOut<List<InventoryLineOutDto>>>> consumeMaterials(
            @RequestBody MrpPrdTaskConsumeMaterialsInDto dto);

    @PostMapping("/task/cancelled/return-materials")
    @Operation(tags = {"MRP Production"}, summary = "Return materials for cancelled production task")
    Mono<ResponseEntity<ApiResponseOut<Void>>> returnMaterials(
            @RequestBody MrpPrdTaskCancelledReturnMaterialsInDto dto);

    @PostMapping("/po/finished/receive-finished-goods")
    @Operation(tags = {"MRP Production"}, summary = "Receive finished goods from production order")
    Mono<ResponseEntity<ApiResponseOut<Void>>> receiveFinishedGoods(
            @RequestBody MrpPrdReceiveFinishedGoodsInDto dto);
}
