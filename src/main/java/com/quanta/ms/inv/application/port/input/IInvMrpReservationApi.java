package com.quanta.ms.inv.application.port.input;

import com.quanta.common.response.ApiResponseOut;
import com.quanta.ms.inv.application.dto.in.mrpreservation.*;
import com.quanta.ms.inv.application.dto.out.MrpReservationLineOutDto;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RequestMapping("/api/v1/inv/mrp-reservations")
public interface IInvMrpReservationApi {

    @PostMapping("/lines/upsert")
    @Operation(tags = {"MRP Reservations"}, summary = "Upsert MRP reservation lines")
    Mono<ResponseEntity<ApiResponseOut<List<MrpReservationLineOutDto>>>> upsertLines(
            @RequestBody UpsertMrpReservationLinesInDto dto);

    @PostMapping("/lines/list")
    @Operation(tags = {"MRP Reservations"}, summary = "List MRP reservation lines")
    Mono<ResponseEntity<ApiResponseOut<List<MrpReservationLineOutDto>>>> listLines(
            @RequestBody MrpReservationKeyInDto dto);

    @PostMapping("/release")
    @Operation(tags = {"MRP Reservations"}, summary = "Release MRP reservations")
    Mono<ResponseEntity<ApiResponseOut<List<MrpReservationLineOutDto>>>> release(
            @RequestBody ReleaseMrpReservationInDto dto);

    @PostMapping("/consume/production")
    @Operation(tags = {"MRP Reservations"}, summary = "Consume MRP reservations for production")
    Mono<ResponseEntity<ApiResponseOut<List<MrpReservationLineOutDto>>>> consumeForProduction(
            @RequestBody ConsumeMrpReservationInDto dto);
}
