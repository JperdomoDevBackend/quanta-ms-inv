package com.quanta.ms.inv.application.impl;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.common.exception.exceptions.ApplicationException;
import com.quanta.ms.inv.application.dto.in.create.CreateInvWarehouseInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvWarehouseInDto;
import com.quanta.ms.inv.application.dto.out.InvWarehouseAvailableOutDto;
import com.quanta.ms.inv.application.port.interactor.IInvWarehouseService;
import com.quanta.ms.inv.application.port.output.IInvWarehouseRepository;
import com.quanta.ms.inv.domain.mappers.IInvWarehouseMapper;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvWarehouse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class InvWarehouseService implements IInvWarehouseService {

    private final IInvWarehouseRepository repository;
    private final IInvWarehouseMapper mapper;

    @Override
    public Mono<InvWarehouse> save(CreateInvWarehouseInDto dto) {
        return repository.save(mapper.toDomain(dto));
    }

    @Override
    public Mono<InvWarehouse> update(UpdateInvWarehouseInDto dto) {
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
    public Mono<List<InvWarehouse>> findAllByRecordStateIn(List<String> recordStates) {
        return repository.findAllByRecordStateIn(recordStates);
    }

    @Override
    public Mono<InvWarehouse> findByIdAndRecordStateIn(Integer id, List<String> recordStates) {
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
    public Mono<InvWarehouseAvailableOutDto> findWarehousesAvailableByProduct(Integer materialProductId) {
        return repository.findWarehousesAvailableByProduct(materialProductId);
    }
}
