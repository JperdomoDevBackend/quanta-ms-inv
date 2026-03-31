package com.quanta.ms.inv.application.port.input;

import com.quanta.common.response.ApiResponseOut;
import com.quanta.ms.inv.application.dto.in.create.CreateInvUserInventoryRulesInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvUserInventoryRulesInDto;
import com.quanta.ms.inv.application.dto.out.InvUserInventoryRulesOutDto;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RequestMapping("/api/v1/inv/user-inventory-rules")
public interface IInvUserInventoryRulesApi {

    @GetMapping
    @Operation(tags = {"User Inventory Rules"}, summary = "List user inventory rules by record states")
    Mono<ResponseEntity<ApiResponseOut<List<InvUserInventoryRulesOutDto>>>> findAll(
            @RequestParam List<String> recordStates);

    @GetMapping("/{id}")
    @Operation(tags = {"User Inventory Rules"}, summary = "Get user inventory rule by ID")
    Mono<ResponseEntity<ApiResponseOut<InvUserInventoryRulesOutDto>>> findById(
            @PathVariable Integer id,
            @RequestParam List<String> recordStates);

    @PostMapping
    @Operation(tags = {"User Inventory Rules"}, summary = "Create user inventory rule")
    Mono<ResponseEntity<ApiResponseOut<InvUserInventoryRulesOutDto>>> create(
            @RequestBody CreateInvUserInventoryRulesInDto dto);

    @PutMapping
    @Operation(tags = {"User Inventory Rules"}, summary = "Update user inventory rule")
    Mono<ResponseEntity<ApiResponseOut<InvUserInventoryRulesOutDto>>> update(
            @RequestBody UpdateInvUserInventoryRulesInDto dto);

    @DeleteMapping("/{id}")
    @Operation(tags = {"User Inventory Rules"}, summary = "Delete user inventory rule (soft)")
    Mono<ResponseEntity<ApiResponseOut<Void>>> deleteById(@PathVariable Integer id);

    @PatchMapping("/{id}/record-state")
    @Operation(tags = {"User Inventory Rules"}, summary = "Update user inventory rule record state")
    Mono<ResponseEntity<ApiResponseOut<Void>>> updateRecordState(
            @PathVariable Integer id,
            @RequestParam String recordState);
}
