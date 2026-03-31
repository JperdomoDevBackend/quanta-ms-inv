package com.quanta.ms.inv.application.port.input;

import com.quanta.common.response.ApiResponseOut;
import com.quanta.ms.inv.application.dto.in.FindAvailablePositionsInDto;
import com.quanta.ms.inv.application.dto.in.command.InvInventoryMoveBatchInDto;
import com.quanta.ms.inv.application.dto.in.create.CreateInvInventoryInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvInventoryInDto;
import com.quanta.ms.inv.application.dto.out.InvInventoryAvailablePositionOutDto;
import com.quanta.ms.inv.application.dto.out.InvInventoryOutDto;
import com.quanta.ms.inv.application.dto.out.InvInventoryProductPositionsOutDto;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RequestMapping("/api/v1/inv/inventories")
public interface IInvInventoryApi {

    @GetMapping
    @Operation(tags = {"Inventories"}, summary = "List inventories by record states")
    Mono<ResponseEntity<ApiResponseOut<List<InvInventoryOutDto>>>> findAll(
            @RequestParam List<String> recordStates);

    @GetMapping("/{id}")
    @Operation(tags = {"Inventories"}, summary = "Get inventory by ID")
    Mono<ResponseEntity<ApiResponseOut<InvInventoryOutDto>>> findById(
            @PathVariable Integer id,
            @RequestParam List<String> recordStates);

    @PostMapping
    @Operation(tags = {"Inventories"}, summary = "Create inventory")
    Mono<ResponseEntity<ApiResponseOut<InvInventoryOutDto>>> create(
            @RequestBody CreateInvInventoryInDto dto);

    @PutMapping
    @Operation(tags = {"Inventories"}, summary = "Update inventory")
    Mono<ResponseEntity<ApiResponseOut<InvInventoryOutDto>>> update(
            @RequestBody UpdateInvInventoryInDto dto);

    @DeleteMapping("/{id}")
    @Operation(tags = {"Inventories"}, summary = "Delete inventory (soft)")
    Mono<ResponseEntity<ApiResponseOut<Void>>> deleteById(@PathVariable Integer id);

    @PatchMapping("/{id}/record-state")
    @Operation(tags = {"Inventories"}, summary = "Update inventory record state")
    Mono<ResponseEntity<ApiResponseOut<Void>>> updateRecordState(
            @PathVariable Integer id,
            @RequestParam String recordState);

    @GetMapping("/product/{productId}/positions-qty")
    @Operation(tags = {"Inventories"}, summary = "Get inventory positions qty by product")
    Mono<ResponseEntity<ApiResponseOut<InvInventoryProductPositionsOutDto>>> findProductPositions(
            @PathVariable Integer productId,
            @RequestParam List<String> recordStates);

    @PostMapping("/moves/batch")
    @Operation(tags = {"Inventories"}, summary = "Apply batch inventory moves")
    Mono<ResponseEntity<ApiResponseOut<Void>>> moveBatch(
            @RequestBody InvInventoryMoveBatchInDto dto);

    @PostMapping("/available-positions/search")
    @Operation(tags = {"Inventories"}, summary = "Search available inventory positions")
    Mono<ResponseEntity<ApiResponseOut<List<InvInventoryAvailablePositionOutDto>>>> findAvailablePositions(
            @RequestBody FindAvailablePositionsInDto dto);
}
