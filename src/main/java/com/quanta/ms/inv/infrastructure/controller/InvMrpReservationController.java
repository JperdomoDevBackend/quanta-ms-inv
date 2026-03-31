package com.quanta.ms.inv.infrastructure.controller;

import com.quanta.common.response.ApiResponseFactory;
import com.quanta.common.response.ApiResponseOut;
import com.quanta.ms.inv.application.dto.in.mrpreservation.*;
import com.quanta.ms.inv.application.dto.out.MrpReservationLineOutDto;
import com.quanta.ms.inv.application.port.input.IInvMrpReservationApi;
import com.quanta.ms.inv.application.port.interactor.IInvMrpReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inv/mrp-reservations")
@RequiredArgsConstructor
public class InvMrpReservationController implements IInvMrpReservationApi {

    private final IInvMrpReservationService service;

    @Override
    public Mono<ResponseEntity<ApiResponseOut<List<MrpReservationLineOutDto>>>> upsertLines(
            UpsertMrpReservationLinesInDto dto) {
        return service.upsertLines(dto)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<List<MrpReservationLineOutDto>>>> listLines(
            MrpReservationKeyInDto dto) {
        return service.getLines(dto)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<List<MrpReservationLineOutDto>>>> release(
            ReleaseMrpReservationInDto dto) {
        return service.releaseOpen(dto)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<List<MrpReservationLineOutDto>>>> consumeForProduction(
            ConsumeMrpReservationInDto dto) {
        return service.consumeForProduction(dto)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }
}
