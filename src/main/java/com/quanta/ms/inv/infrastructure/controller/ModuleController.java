package com.quanta.ms.inv.infrastructure.controller;

import com.quanta.common.response.ApiResponseFactory;
import com.quanta.common.response.ApiResponseOut;
import com.quanta.ms.inv.application.dto.out.ModulePingOutDto;
import com.quanta.ms.inv.application.port.input.IModuleApi;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/module")
public class ModuleController implements IModuleApi {

    @Override
    public Mono<ResponseEntity<ApiResponseOut<ModulePingOutDto>>> health() {
        return Mono.just(new ModulePingOutDto("quanta-ms-inv", "UP"))
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }
}
