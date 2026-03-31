package com.quanta.ms.inv.infrastructure.controller;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.common.response.ApiResponseFactory;
import com.quanta.common.response.ApiResponseOut;
import com.quanta.domain.reference.enums.common.CommonRecordStateEnum;
import com.quanta.domain.reference.enums.inv.InvTypeProductEnum;
import com.quanta.ms.inv.application.dto.in.create.CreateInvProductInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvProductInDto;
import com.quanta.ms.inv.application.dto.out.InvProductGridRowOutDto;
import com.quanta.ms.inv.application.dto.out.InvProductOutDto;
import com.quanta.ms.inv.application.dto.out.InvProductQtyOutDto;
import com.quanta.ms.inv.application.dto.out.InvProductSearchMinimalOutDto;
import com.quanta.ms.inv.application.port.input.IInvProductApi;
import com.quanta.ms.inv.application.port.interactor.IInvProductService;
import com.quanta.ms.inv.domain.mappers.IInvProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inv/products")
@RequiredArgsConstructor
public class InvProductController implements IInvProductApi {

    private final IInvProductService service;
    private final IInvProductMapper mapper;

    @Override
    public Mono<ResponseEntity<ApiResponseOut<List<InvProductOutDto>>>> findAll(List<String> recordStates) {
        return service.findAllByRecordStateIn(recordStates)
                .map(mapper::toResponseList)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<InvProductOutDto>>> findById(Integer id, List<String> recordStates) {
        return service.findByIdAndRecordStateIn(id, recordStates)
                .map(mapper::toOutDto)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<InvProductOutDto>>> create(CreateInvProductInDto dto) {
        return service.save(dto)
                .map(mapper::toOutDto)
                .map(ApiResponseFactory::ok)
                .map(body -> ResponseEntity.status(HttpStatus.CREATED).body(body));
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<InvProductOutDto>>> update(UpdateInvProductInDto dto) {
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
    public Mono<ResponseEntity<ApiResponseOut<List<InvProductSearchMinimalOutDto>>>> searchMinimal(
            String query, int limit, String type) {
        return service.searchActiveProductsByTextAndLimit(query, limit, type)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<List<InvProductGridRowOutDto>>>> findGrid() {
        return service.findActiveRowsForGrid()
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<List<InvProductSearchMinimalOutDto>>>> findByIds(List<Integer> ids) {
        return service.findAllByIdIn(ids)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<List<InvProductSearchMinimalOutDto>>>> findByIdsAndType(
            List<Integer> ids, InvTypeProductEnum type, List<CommonRecordStateEnum> recordStates) {
        return service.findAllByIdInAndTypeAndRecordStateIn(ids, type, recordStates)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<List<InvProductQtyOutDto>>>> findQtyGrid(
            InvTypeProductEnum type, List<CommonRecordStateEnum> recordStates) {
        return service.findQtyGridRowsByTypeAndRecordStateIn(type, recordStates)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }
}
