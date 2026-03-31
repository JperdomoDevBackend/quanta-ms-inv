package com.quanta.ms.inv.application.port.input;

import com.quanta.common.response.ApiResponseOut;
import com.quanta.ms.inv.application.dto.in.putaway.RequestInvPutAwayDocInDto;
import com.quanta.ms.inv.application.dto.out.InvPutAwayDocOutDto;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RequestMapping("/api/v1/inv/putaway-docs")
public interface IInvPutAwayDocApi {

    @PostMapping("/by-ref")
    @Operation(tags = {"PutAway Docs"}, summary = "Find putaway docs by reference")
    Mono<ResponseEntity<ApiResponseOut<List<InvPutAwayDocOutDto>>>> findByRef(
            @RequestBody RequestInvPutAwayDocInDto dto);
}
