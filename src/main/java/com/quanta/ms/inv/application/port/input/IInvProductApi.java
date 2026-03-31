package com.quanta.ms.inv.application.port.input;

import com.quanta.common.response.ApiResponseOut;
import com.quanta.domain.reference.enums.common.CommonRecordStateEnum;
import com.quanta.domain.reference.enums.inv.InvTypeProductEnum;
import com.quanta.ms.inv.application.dto.in.create.CreateInvProductInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvProductInDto;
import com.quanta.ms.inv.application.dto.out.*;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RequestMapping("/api/v1/inv/products")
public interface IInvProductApi {

    @GetMapping
    @Operation(tags = {"Products"}, summary = "List products by record states")
    Mono<ResponseEntity<ApiResponseOut<List<InvProductOutDto>>>> findAll(
            @RequestParam List<String> recordStates);

    @GetMapping("/{id}")
    @Operation(tags = {"Products"}, summary = "Get product by ID")
    Mono<ResponseEntity<ApiResponseOut<InvProductOutDto>>> findById(
            @PathVariable Integer id,
            @RequestParam List<String> recordStates);

    @PostMapping
    @Operation(tags = {"Products"}, summary = "Create product")
    Mono<ResponseEntity<ApiResponseOut<InvProductOutDto>>> create(
            @RequestBody CreateInvProductInDto dto);

    @PutMapping
    @Operation(tags = {"Products"}, summary = "Update product")
    Mono<ResponseEntity<ApiResponseOut<InvProductOutDto>>> update(
            @RequestBody UpdateInvProductInDto dto);

    @DeleteMapping("/{id}")
    @Operation(tags = {"Products"}, summary = "Delete product (soft)")
    Mono<ResponseEntity<ApiResponseOut<Void>>> deleteById(@PathVariable Integer id);

    @PatchMapping("/{id}/record-state")
    @Operation(tags = {"Products"}, summary = "Update product record state")
    Mono<ResponseEntity<ApiResponseOut<Void>>> updateRecordState(
            @PathVariable Integer id,
            @RequestParam String recordState);

    @GetMapping("/search/minimal")
    @Operation(tags = {"Products"}, summary = "Search products (minimal)")
    Mono<ResponseEntity<ApiResponseOut<List<InvProductSearchMinimalOutDto>>>> searchMinimal(
            @RequestParam String query,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) String type);

    @GetMapping("/grid")
    @Operation(tags = {"Products"}, summary = "Get product grid rows")
    Mono<ResponseEntity<ApiResponseOut<List<InvProductGridRowOutDto>>>> findGrid();

    @GetMapping("/display-by-ids")
    @Operation(tags = {"Products"}, summary = "Get products by IDs")
    Mono<ResponseEntity<ApiResponseOut<List<InvProductSearchMinimalOutDto>>>> findByIds(
            @RequestParam List<Integer> ids);

    @GetMapping("/display-by-ids-type")
    @Operation(tags = {"Products"}, summary = "Get products by IDs, type and record states")
    Mono<ResponseEntity<ApiResponseOut<List<InvProductSearchMinimalOutDto>>>> findByIdsAndType(
            @RequestParam List<Integer> ids,
            @RequestParam InvTypeProductEnum type,
            @RequestParam List<CommonRecordStateEnum> recordStates);

    @GetMapping("/grid/qty")
    @Operation(tags = {"Products"}, summary = "Get product qty grid rows")
    Mono<ResponseEntity<ApiResponseOut<List<InvProductQtyOutDto>>>> findQtyGrid(
            @RequestParam InvTypeProductEnum type,
            @RequestParam List<CommonRecordStateEnum> recordStates);
}
