package com.quanta.ms.inv.application.impl;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.common.exception.exceptions.ApplicationException;
import com.quanta.domain.reference.enums.common.CommonRecordStateEnum;
import com.quanta.ms.inv.application.dto.in.create.CreateInvLocationInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvLocationInDto;
import com.quanta.ms.inv.application.dto.out.InvLocationWarehouseOutDto;
import com.quanta.ms.inv.application.dto.out.InvLocationWarehouseStockOutDto;
import com.quanta.ms.inv.application.port.interactor.IInvLocationService;
import com.quanta.ms.inv.application.port.output.IInvLocationRepository;
import com.quanta.ms.inv.domain.mappers.IInvLocationMapper;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvLocation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class InvLocationService implements IInvLocationService {

    private final IInvLocationRepository repository;
    private final IInvLocationMapper mapper;

    @Override
    public Mono<InvLocation> save(CreateInvLocationInDto dto) {
        return repository.save(mapper.toDomain(dto));
    }

    @Override
    public Mono<InvLocation> update(UpdateInvLocationInDto dto) {
        return repository.findById(dto.id())
                .switchIfEmpty(Mono.error(new ApplicationException(
                        ErrorInvEnum.ERROR_NOT_FOUND.getMessage() + " " + dto.id(),
                        ErrorInvEnum.ERROR_NOT_FOUND.getCode(),
                        HttpStatus.NOT_FOUND)))
                .flatMap(existing -> repository.update(mapper.toDomain(dto)));
    }

    @Override
    public Mono<Void> deleteById(Integer id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new ApplicationException(
                        ErrorInvEnum.ERROR_NOT_FOUND.getMessage() + " " + id,
                        ErrorInvEnum.ERROR_NOT_FOUND.getCode(),
                        HttpStatus.NOT_FOUND)))
                .flatMap(existing -> repository.deleteById(id));
    }

    @Override
    public Mono<List<InvLocation>> findAllByRecordStateIn(List<String> recordStates) {
        return repository.findAllByRecordStateIn(recordStates);
    }

    @Override
    public Mono<InvLocation> findByIdAndRecordStateIn(Integer id, List<String> recordStates) {
        return repository.findByIdAndRecordStateIn(id, recordStates)
                .switchIfEmpty(Mono.error(new ApplicationException(
                        ErrorInvEnum.ERROR_NOT_FOUND.getMessage() + " " + id,
                        ErrorInvEnum.ERROR_NOT_FOUND.getCode(),
                        HttpStatus.NOT_FOUND)));
    }

    @Override
    public Mono<Void> updateRecordState(Integer id, RecordStateEnum recordStateEnum) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new ApplicationException(
                        ErrorInvEnum.ERROR_NOT_FOUND.getMessage() + " " + id,
                        ErrorInvEnum.ERROR_NOT_FOUND.getCode(),
                        HttpStatus.NOT_FOUND)))
                .flatMap(entity -> {
                    entity.setRecordState(recordStateEnum.getValue());
                    return repository.update(entity).then();
                });
    }

    @Override
    public Mono<List<InvLocationWarehouseOutDto>> findAllLocationWarehousesActive(
            List<CommonRecordStateEnum> recordStates) {
        List<String> states = recordStates.stream()
                .map(s -> s.name().toLowerCase())
                .collect(Collectors.toList());
        return repository.findAllLocationWarehousesActive(states);
    }

    @Override
    public Mono<List<InvLocationWarehouseStockOutDto>> findLocationByProduct(Integer productId) {
        return repository.findLocationWarehouseStockAvailableByProduct(productId);
    }

    @Override
    public Mono<List<InvLocationWarehouseStockOutDto>> findLocationByProductAndWarehouse(
            Integer productId, Integer warehouseId) {
        return repository.findLocationWarehouseStockAvailableByProductAndWarehouse(productId, warehouseId);
    }
}
