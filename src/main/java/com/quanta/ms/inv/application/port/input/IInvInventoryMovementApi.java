package com.quanta.ms.inv.application.port.input;

import com.quanta.common.response.ApiResponseOut;
import com.quanta.ms.inv.application.dto.in.create.CreateInvInventoryMovementInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvInventoryMovementInDto;
import com.quanta.ms.inv.application.dto.out.InvInventoryMovementOutDto;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RequestMapping("/api/v1/inv/inventory-movements")
public interface IInvInventoryMovementApi {

    @GetMapping
    @Operation(tags = {"Inventory Movements"}, summary = "List inventory movements by record states")
    Mono<ResponseEntity<ApiResponseOut<List<InvInventoryMovementOutDto>>>> findAll(
            @RequestParam List<String> recordStates);

    @GetMapping("/{id}")
    @Operation(tags = {"Inventory Movements"}, summary = "Get inventory movement by ID")
    Mono<ResponseEntity<ApiResponseOut<InvInventoryMovementOutDto>>> findById(
            @PathVariable Integer id,
            @RequestParam List<String> recordStates);

    @PostMapping
    @Operation(tags = {"Inventory Movements"}, summary = "Create inventory movement")
    Mono<ResponseEntity<ApiResponseOut<InvInventoryMovementOutDto>>> create(
            @RequestBody CreateInvInventoryMovementInDto dto);

    @PutMapping
    @Operation(tags = {"Inventory Movements"}, summary = "Update inventory movement")
    Mono<ResponseEntity<ApiResponseOut<InvInventoryMovementOutDto>>> update(
            @RequestBody UpdateInvInventoryMovementInDto dto);

    @DeleteMapping("/{id}")
    @Operation(tags = {"Inventory Movements"}, summary = "Delete inventory movement (soft)")
    Mono<ResponseEntity<ApiResponseOut<Void>>> deleteById(@PathVariable Integer id);

    @PatchMapping("/{id}/record-state")
    @Operation(tags = {"Inventory Movements"}, summary = "Update inventory movement record state")
    Mono<ResponseEntity<ApiResponseOut<Void>>> updateRecordState(
            @PathVariable Integer id,
            @RequestParam String recordState);
}
