package com.quanta.ms.inv.infrastructure.controller;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.common.response.ApiResponseFactory;
import com.quanta.common.response.ApiResponseOut;
import com.quanta.ms.inv.application.dto.in.create.CreateInvUserInventoryRulesInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvUserInventoryRulesInDto;
import com.quanta.ms.inv.application.dto.out.InvUserInventoryRulesOutDto;
import com.quanta.ms.inv.application.port.input.IInvUserInventoryRulesApi;
import com.quanta.ms.inv.application.port.interactor.IInvUserInventoryRulesService;
import com.quanta.ms.inv.domain.mappers.IInvUserInventoryRulesMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inv/user-inventory-rules")
@RequiredArgsConstructor
public class InvUserInventoryRulesController implements IInvUserInventoryRulesApi {

    private final IInvUserInventoryRulesService service;
    private final IInvUserInventoryRulesMapper mapper;

    @Override
    public Mono<ResponseEntity<ApiResponseOut<List<InvUserInventoryRulesOutDto>>>> findAll(List<String> recordStates) {
        return service.findAllByRecordStateIn(recordStates)
                .map(mapper::toResponseList)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<InvUserInventoryRulesOutDto>>> findById(Integer id, List<String> recordStates) {
        return service.findByIdAndRecordStateIn(id, recordStates)
                .map(mapper::toOutDto)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<InvUserInventoryRulesOutDto>>> create(CreateInvUserInventoryRulesInDto dto) {
        return service.save(dto)
                .map(mapper::toOutDto)
                .map(ApiResponseFactory::ok)
                .map(body -> ResponseEntity.status(HttpStatus.CREATED).body(body));
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<InvUserInventoryRulesOutDto>>> update(UpdateInvUserInventoryRulesInDto dto) {
        return service.update(dto)
                .map(mapper::toOutDto)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> deleteById(Integer id) {
        return service.deleteById(id)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> updateRecordState(Integer id, String recordState) {
        return service.updateRecordState(id, RecordStateEnum.fromValue(recordState))
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }
}
