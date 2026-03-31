package com.quanta.ms.inv.application.port.input;

import com.quanta.common.response.ApiResponseOut;
import com.quanta.ms.inv.application.dto.out.ModulePingOutDto;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import reactor.core.publisher.Mono;

@RequestMapping("/module")
public interface IModuleApi {

    @GetMapping({"/health", "/heal"})
    @Operation(tags = {"Module"}, summary = "Module health ping")
    Mono<ResponseEntity<ApiResponseOut<ModulePingOutDto>>> health();
}
