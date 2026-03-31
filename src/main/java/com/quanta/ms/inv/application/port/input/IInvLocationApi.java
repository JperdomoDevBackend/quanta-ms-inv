package com.quanta.ms.inv.application.port.input;

import com.quanta.common.response.ApiResponseOut;
import com.quanta.ms.inv.application.dto.in.create.CreateInvLocationInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvLocationInDto;
import com.quanta.ms.inv.application.dto.out.InvLocationOutDto;
import com.quanta.ms.inv.application.dto.out.InvLocationWarehouseOutDto;
import com.quanta.ms.inv.application.dto.out.InvLocationWarehouseStockOutDto;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RequestMapping("/api/v1/inv/locations")
public interface IInvLocationApi {

    @GetMapping
    @Operation(tags = {"Locations"}, summary = "List locations by record states")
    Mono<ResponseEntity<ApiResponseOut<List<InvLocationOutDto>>>> findAll(
            @RequestParam List<String> recordStates);

    @GetMapping("/{id}")
    @Operation(tags = {"Locations"}, summary = "Get location by ID")
    Mono<ResponseEntity<ApiResponseOut<InvLocationOutDto>>> findById(
            @PathVariable Integer id,
            @RequestParam List<String> recordStates);

    @PostMapping
    @Operation(tags = {"Locations"}, summary = "Create location")
    Mono<ResponseEntity<ApiResponseOut<InvLocationOutDto>>> create(
            @RequestBody CreateInvLocationInDto dto);

    @PutMapping
    @Operation(tags = {"Locations"}, summary = "Update location")
    Mono<ResponseEntity<ApiResponseOut<InvLocationOutDto>>> update(
            @RequestBody UpdateInvLocationInDto dto);

    @DeleteMapping("/{id}")
    @Operation(tags = {"Locations"}, summary = "Delete location (soft)")
    Mono<ResponseEntity<ApiResponseOut<Void>>> deleteById(@PathVariable Integer id);

    @PatchMapping("/{id}/record-state")
    @Operation(tags = {"Locations"}, summary = "Update location record state")
    Mono<ResponseEntity<ApiResponseOut<Void>>> updateRecordState(
            @PathVariable Integer id,
            @RequestParam String recordState);

    @GetMapping("/with-warehouses")
    @Operation(tags = {"Locations"}, summary = "List locations with warehouse info")
    Mono<ResponseEntity<ApiResponseOut<List<InvLocationWarehouseOutDto>>>> findAllWithWarehouses(
            @RequestParam List<String> recordStates);

    @GetMapping("/stock/by-product/{productId}")
    @Operation(tags = {"Locations"}, summary = "Get stock positions by product")
    Mono<ResponseEntity<ApiResponseOut<List<InvLocationWarehouseStockOutDto>>>> findStockByProduct(
            @PathVariable Integer productId);

    @GetMapping("/stock/by-product/{productId}/warehouse/{warehouseId}")
    @Operation(tags = {"Locations"}, summary = "Get stock positions by product and warehouse")
    Mono<ResponseEntity<ApiResponseOut<List<InvLocationWarehouseStockOutDto>>>> findStockByProductAndWarehouse(
            @PathVariable Integer productId,
            @PathVariable Integer warehouseId);
}
