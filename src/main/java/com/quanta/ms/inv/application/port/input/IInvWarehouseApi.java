package com.quanta.ms.inv.application.port.input;

import com.quanta.common.response.ApiResponseOut;
import com.quanta.ms.inv.application.dto.in.create.CreateInvWarehouseInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvWarehouseInDto;
import com.quanta.ms.inv.application.dto.out.InvWarehouseOutDto;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RequestMapping("/api/v1/inv/warehouses")
public interface IInvWarehouseApi {

    @GetMapping
    @Operation(tags = {"Warehouses"}, summary = "List warehouses by record states")
    Mono<ResponseEntity<ApiResponseOut<List<InvWarehouseOutDto>>>> findAll(
            @RequestParam List<String> recordStates);

    @GetMapping("/{id}")
    @Operation(tags = {"Warehouses"}, summary = "Get warehouse by ID")
    Mono<ResponseEntity<ApiResponseOut<InvWarehouseOutDto>>> findById(
            @PathVariable Integer id,
            @RequestParam List<String> recordStates);

    @PostMapping
    @Operation(tags = {"Warehouses"}, summary = "Create warehouse")
    Mono<ResponseEntity<ApiResponseOut<InvWarehouseOutDto>>> create(
            @RequestBody CreateInvWarehouseInDto dto);

    @PutMapping
    @Operation(tags = {"Warehouses"}, summary = "Update warehouse")
    Mono<ResponseEntity<ApiResponseOut<InvWarehouseOutDto>>> update(
            @RequestBody UpdateInvWarehouseInDto dto);

    @DeleteMapping("/{id}")
    @Operation(tags = {"Warehouses"}, summary = "Delete warehouse (soft)")
    Mono<ResponseEntity<ApiResponseOut<Void>>> deleteById(@PathVariable Integer id);

    @PatchMapping("/{id}/record-state")
    @Operation(tags = {"Warehouses"}, summary = "Update warehouse record state")
    Mono<ResponseEntity<ApiResponseOut<Void>>> updateRecordState(
            @PathVariable Integer id,
            @RequestParam String recordState);
}
