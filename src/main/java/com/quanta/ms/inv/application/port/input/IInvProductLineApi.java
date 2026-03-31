package com.quanta.ms.inv.application.port.input;

import com.quanta.common.response.ApiResponseOut;
import com.quanta.ms.inv.application.dto.in.create.CreateInvProductLineInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvProductLineInDto;
import com.quanta.ms.inv.application.dto.out.InvProductLineOutDto;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RequestMapping("/api/v1/inv/product-lines")
public interface IInvProductLineApi {

    @GetMapping
    @Operation(tags = {"Product Lines"}, summary = "List product lines by record states")
    Mono<ResponseEntity<ApiResponseOut<List<InvProductLineOutDto>>>> findAll(
            @RequestParam List<String> recordStates);

    @GetMapping("/{id}")
    @Operation(tags = {"Product Lines"}, summary = "Get product line by ID")
    Mono<ResponseEntity<ApiResponseOut<InvProductLineOutDto>>> findById(
            @PathVariable Integer id,
            @RequestParam List<String> recordStates);

    @PostMapping
    @Operation(tags = {"Product Lines"}, summary = "Create product line")
    Mono<ResponseEntity<ApiResponseOut<InvProductLineOutDto>>> create(
            @RequestBody CreateInvProductLineInDto dto);

    @PutMapping
    @Operation(tags = {"Product Lines"}, summary = "Update product line")
    Mono<ResponseEntity<ApiResponseOut<InvProductLineOutDto>>> update(
            @RequestBody UpdateInvProductLineInDto dto);

    @DeleteMapping("/{id}")
    @Operation(tags = {"Product Lines"}, summary = "Delete product line (soft)")
    Mono<ResponseEntity<ApiResponseOut<Void>>> deleteById(@PathVariable Integer id);

    @PatchMapping("/{id}/record-state")
    @Operation(tags = {"Product Lines"}, summary = "Update product line record state")
    Mono<ResponseEntity<ApiResponseOut<Void>>> updateRecordState(
            @PathVariable Integer id,
            @RequestParam String recordState);
}
