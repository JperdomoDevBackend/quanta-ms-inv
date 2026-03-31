package com.quanta.ms.inv.application.impl;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.common.exception.exceptions.ApplicationException;
import com.quanta.ms.inv.application.dto.in.create.CreateInvInventoryMovementInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvInventoryMovementInDto;
import com.quanta.ms.inv.application.port.interactor.IInvInventoryMovementService;
import com.quanta.ms.inv.application.port.output.IInvInventoryMovementRepository;
import com.quanta.ms.inv.domain.mappers.IInvInventoryMapper;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvInventoryMovement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class InvInventoryMovementService implements IInvInventoryMovementService {

    private final IInvInventoryMovementRepository repository;
    private final IInvInventoryMapper mapper;

    @Override
    public Mono<InvInventoryMovement> save(CreateInvInventoryMovementInDto dto) {
        return repository.save(mapper.toMovementDomain(dto));
    }

    @Override
    public Mono<InvInventoryMovement> update(UpdateInvInventoryMovementInDto dto) {
        return repository.findById(dto.id())
                .switchIfEmpty(Mono.error(new ApplicationException(
                        ErrorInvEnum.ERROR_NOT_FOUND.getMessage() + " " + dto.id(),
                        ErrorInvEnum.ERROR_NOT_FOUND.getCode(),
                        HttpStatus.NOT_FOUND)))
                .flatMap(existing -> repository.update(mapper.toMovementDomain(dto)));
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
    public Mono<List<InvInventoryMovement>> findAllByRecordStateIn(List<String> recordStates) {
        return repository.findAllByRecordStateIn(recordStates);
    }

    @Override
    public Mono<InvInventoryMovement> findByIdAndRecordStateIn(Integer id, List<String> recordStates) {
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
}
