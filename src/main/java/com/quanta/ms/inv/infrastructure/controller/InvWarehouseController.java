package com.quanta.ms.inv.infrastructure.controller;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.common.response.ApiResponseFactory;
import com.quanta.common.response.ApiResponseOut;
import com.quanta.ms.inv.application.dto.in.create.CreateInvWarehouseInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvWarehouseInDto;
import com.quanta.ms.inv.application.dto.out.InvWarehouseOutDto;
import com.quanta.ms.inv.application.port.input.IInvWarehouseApi;
import com.quanta.ms.inv.application.port.interactor.IInvWarehouseService;
import com.quanta.ms.inv.domain.mappers.IInvWarehouseMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inv/warehouses")
@RequiredArgsConstructor
public class InvWarehouseController implements IInvWarehouseApi {

    private final IInvWarehouseService service;
    private final IInvWarehouseMapper mapper;

    @Override
    public Mono<ResponseEntity<ApiResponseOut<List<InvWarehouseOutDto>>>> findAll(List<String> recordStates) {
        return service.findAllByRecordStateIn(recordStates)
                .map(mapper::toResponseList)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<InvWarehouseOutDto>>> findById(Integer id, List<String> recordStates) {
        return service.findByIdAndRecordStateIn(id, recordStates)
                .map(mapper::toOutDto)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<InvWarehouseOutDto>>> create(CreateInvWarehouseInDto dto) {
        return service.save(dto)
                .map(mapper::toOutDto)
                .map(ApiResponseFactory::ok)
                .map(body -> ResponseEntity.status(HttpStatus.CREATED).body(body));
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<InvWarehouseOutDto>>> update(UpdateInvWarehouseInDto dto) {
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
