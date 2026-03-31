package com.quanta.ms.inv.application.port.input;

import com.quanta.common.response.ApiResponseOut;
import com.quanta.ms.inv.application.dto.in.create.CreateInvProductBomInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvProductBomInDto;
import com.quanta.ms.inv.application.dto.out.InvProductBomOutDto;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RequestMapping("/api/v1/inv/product-boms")
public interface IInvProductBomApi {

    @GetMapping
    @Operation(tags = {"Product BOMs"}, summary = "List product BOMs by record states")
    Mono<ResponseEntity<ApiResponseOut<List<InvProductBomOutDto>>>> findAll(
            @RequestParam List<String> recordStates);

    @GetMapping("/{id}")
    @Operation(tags = {"Product BOMs"}, summary = "Get product BOM by ID")
    Mono<ResponseEntity<ApiResponseOut<InvProductBomOutDto>>> findById(
            @PathVariable Integer id,
            @RequestParam List<String> recordStates);

    @PostMapping
    @Operation(tags = {"Product BOMs"}, summary = "Create product BOM")
    Mono<ResponseEntity<ApiResponseOut<InvProductBomOutDto>>> create(
            @RequestBody CreateInvProductBomInDto dto);

    @PutMapping
    @Operation(tags = {"Product BOMs"}, summary = "Update product BOM")
    Mono<ResponseEntity<ApiResponseOut<InvProductBomOutDto>>> update(
            @RequestBody UpdateInvProductBomInDto dto);

    @DeleteMapping("/{id}")
    @Operation(tags = {"Product BOMs"}, summary = "Delete product BOM (soft)")
    Mono<ResponseEntity<ApiResponseOut<Void>>> deleteById(@PathVariable Integer id);

    @PatchMapping("/{id}/record-state")
    @Operation(tags = {"Product BOMs"}, summary = "Update product BOM record state")
    Mono<ResponseEntity<ApiResponseOut<Void>>> updateRecordState(
            @PathVariable Integer id,
            @RequestParam String recordState);
}
