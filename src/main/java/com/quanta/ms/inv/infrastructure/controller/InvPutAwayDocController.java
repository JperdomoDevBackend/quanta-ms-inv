package com.quanta.ms.inv.infrastructure.controller;

import com.quanta.common.response.ApiResponseFactory;
import com.quanta.common.response.ApiResponseOut;
import com.quanta.ms.inv.application.dto.in.putaway.RequestInvPutAwayDocInDto;
import com.quanta.ms.inv.application.dto.out.InvPutAwayDocOutDto;
import com.quanta.ms.inv.application.port.input.IInvPutAwayDocApi;
import com.quanta.ms.inv.application.port.interactor.IInvPutAwayDocService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inv/putaway-docs")
@RequiredArgsConstructor
public class InvPutAwayDocController implements IInvPutAwayDocApi {

    private final IInvPutAwayDocService service;

    @Override
    public Mono<ResponseEntity<ApiResponseOut<List<InvPutAwayDocOutDto>>>> findByRef(
            RequestInvPutAwayDocInDto dto) {
        return service.findAllByRefTypeAndRefIdInAndRecordStateIn(dto)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }
}
