package com.quanta.ms.inv.infrastructure.controller;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.common.response.ApiResponseFactory;
import com.quanta.common.response.ApiResponseOut;
import com.quanta.ms.inv.application.dto.in.create.CreateInvInventoryMovementInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvInventoryMovementInDto;
import com.quanta.ms.inv.application.dto.out.InvInventoryMovementOutDto;
import com.quanta.ms.inv.application.port.input.IInvInventoryMovementApi;
import com.quanta.ms.inv.application.port.interactor.IInvInventoryMovementService;
import com.quanta.ms.inv.domain.mappers.IInvInventoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inv/inventory-movements")
@RequiredArgsConstructor
public class InvInventoryMovementController implements IInvInventoryMovementApi {

    private final IInvInventoryMovementService service;
    private final IInvInventoryMapper mapper;

    @Override
    public Mono<ResponseEntity<ApiResponseOut<List<InvInventoryMovementOutDto>>>> findAll(List<String> recordStates) {
        return service.findAllByRecordStateIn(recordStates)
                .map(mapper::toMovementResponseList)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<InvInventoryMovementOutDto>>> findById(Integer id, List<String> recordStates) {
        return service.findByIdAndRecordStateIn(id, recordStates)
                .map(mapper::toMovementOutDto)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<InvInventoryMovementOutDto>>> create(CreateInvInventoryMovementInDto dto) {
        return service.save(dto)
                .map(mapper::toMovementOutDto)
                .map(ApiResponseFactory::ok)
                .map(body -> ResponseEntity.status(HttpStatus.CREATED).body(body));
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<InvInventoryMovementOutDto>>> update(UpdateInvInventoryMovementInDto dto) {
        return service.update(dto)
                .map(mapper::toMovementOutDto)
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
