package com.quanta.ms.inv.infrastructure.controller;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.common.response.ApiResponseFactory;
import com.quanta.common.response.ApiResponseOut;
import com.quanta.domain.reference.enums.common.CommonRecordStateEnum;
import com.quanta.ms.inv.application.dto.in.FindAvailablePositionsInDto;
import com.quanta.ms.inv.application.dto.in.command.InvInventoryMoveBatchInDto;
import com.quanta.ms.inv.application.dto.in.create.CreateInvInventoryInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvInventoryInDto;
import com.quanta.ms.inv.application.dto.out.InvInventoryAvailablePositionOutDto;
import com.quanta.ms.inv.application.dto.out.InvInventoryOutDto;
import com.quanta.ms.inv.application.dto.out.InvInventoryProductPositionsOutDto;
import com.quanta.ms.inv.application.port.input.IInvInventoryApi;
import com.quanta.ms.inv.application.port.interactor.IInvInventoryService;
import com.quanta.ms.inv.domain.mappers.IInvInventoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inv/inventories")
@RequiredArgsConstructor
public class InvInventoryController implements IInvInventoryApi {

    private final IInvInventoryService service;
    private final IInvInventoryMapper mapper;

    @Override
    public Mono<ResponseEntity<ApiResponseOut<List<InvInventoryOutDto>>>> findAll(List<String> recordStates) {
        return service.findAllByRecordStateIn(recordStates)
                .map(mapper::toResponseList)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<InvInventoryOutDto>>> findById(Integer id, List<String> recordStates) {
        return service.findByIdAndRecordStateIn(id, recordStates)
                .map(mapper::toOutDto)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<InvInventoryOutDto>>> create(CreateInvInventoryInDto dto) {
        return service.save(dto)
                .map(mapper::toOutDto)
                .map(ApiResponseFactory::ok)
                .map(body -> ResponseEntity.status(HttpStatus.CREATED).body(body));
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<InvInventoryOutDto>>> update(UpdateInvInventoryInDto dto) {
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

    @Override
    public Mono<ResponseEntity<ApiResponseOut<InvInventoryProductPositionsOutDto>>> findProductPositions(
            Integer productId, List<String> recordStates) {
        List<CommonRecordStateEnum> states = recordStates.stream()
                .map(CommonRecordStateEnum::valueOf)
                .toList();
        return service.findProductPositionQtyByProductIdAndRecordStateIn(productId, states)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> moveBatch(InvInventoryMoveBatchInDto dto) {
        return service.moveBatch(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<List<InvInventoryAvailablePositionOutDto>>>> findAvailablePositions(
            FindAvailablePositionsInDto dto) {
        return service.findAvailablePositions(dto)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }
}
