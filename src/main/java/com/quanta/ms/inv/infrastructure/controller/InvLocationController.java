package com.quanta.ms.inv.infrastructure.controller;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.common.response.ApiResponseFactory;
import com.quanta.common.response.ApiResponseOut;
import com.quanta.domain.reference.enums.common.CommonRecordStateEnum;
import com.quanta.ms.inv.application.dto.in.create.CreateInvLocationInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvLocationInDto;
import com.quanta.ms.inv.application.dto.out.InvLocationOutDto;
import com.quanta.ms.inv.application.dto.out.InvLocationWarehouseOutDto;
import com.quanta.ms.inv.application.dto.out.InvLocationWarehouseStockOutDto;
import com.quanta.ms.inv.application.port.input.IInvLocationApi;
import com.quanta.ms.inv.application.port.interactor.IInvLocationService;
import com.quanta.ms.inv.domain.mappers.IInvLocationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inv/locations")
@RequiredArgsConstructor
public class InvLocationController implements IInvLocationApi {

    private final IInvLocationService service;
    private final IInvLocationMapper mapper;

    @Override
    public Mono<ResponseEntity<ApiResponseOut<List<InvLocationOutDto>>>> findAll(List<String> recordStates) {
        return service.findAllByRecordStateIn(recordStates)
                .map(mapper::toResponseList)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<InvLocationOutDto>>> findById(Integer id, List<String> recordStates) {
        return service.findByIdAndRecordStateIn(id, recordStates)
                .map(mapper::toOutDto)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<InvLocationOutDto>>> create(CreateInvLocationInDto dto) {
        return service.save(dto)
                .map(mapper::toOutDto)
                .map(ApiResponseFactory::ok)
                .map(body -> ResponseEntity.status(HttpStatus.CREATED).body(body));
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<InvLocationOutDto>>> update(UpdateInvLocationInDto dto) {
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
    public Mono<ResponseEntity<ApiResponseOut<List<InvLocationWarehouseOutDto>>>> findAllWithWarehouses(
            List<String> recordStates) {
        List<CommonRecordStateEnum> states = recordStates.stream()
                .map(CommonRecordStateEnum::valueOf)
                .toList();
        return service.findAllLocationWarehousesActive(states)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<List<InvLocationWarehouseStockOutDto>>>> findStockByProduct(
            Integer productId) {
        return service.findLocationByProduct(productId)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<List<InvLocationWarehouseStockOutDto>>>> findStockByProductAndWarehouse(
            Integer productId, Integer warehouseId) {
        return service.findLocationByProductAndWarehouse(productId, warehouseId)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }
}
