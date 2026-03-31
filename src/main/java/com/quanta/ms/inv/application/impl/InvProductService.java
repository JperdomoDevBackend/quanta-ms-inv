package com.quanta.ms.inv.application.impl;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.common.exception.exceptions.ApplicationException;
import com.quanta.domain.reference.enums.common.CommonRecordStateEnum;
import com.quanta.domain.reference.enums.inv.InvTypeProductEnum;
import com.quanta.ms.inv.application.dto.in.create.CreateInvProductInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvProductInDto;
import com.quanta.ms.inv.application.dto.out.InvProductGridRowOutDto;
import com.quanta.ms.inv.application.dto.out.InvProductQtyOutDto;
import com.quanta.ms.inv.application.dto.out.InvProductSearchMinimalOutDto;
import com.quanta.ms.inv.application.port.interactor.IInvProductService;
import com.quanta.ms.inv.application.port.output.IInvProductRepository;
import com.quanta.ms.inv.domain.mappers.IInvProductMapper;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvProduct;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class InvProductService implements IInvProductService {

    private final IInvProductRepository repository;
    private final IInvProductMapper mapper;

    @Override
    public Mono<InvProduct> save(CreateInvProductInDto dto) {
        return repository.save(mapper.toDomain(dto));
    }

    @Override
    public Mono<InvProduct> update(UpdateInvProductInDto dto) {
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
    public Mono<List<InvProduct>> findAllByRecordStateIn(List<String> recordStates) {
        return repository.findAllByRecordStateIn(recordStates);
    }

    @Override
    public Mono<InvProduct> findByIdAndRecordStateIn(Integer id, List<String> recordStates) {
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
    public Mono<List<InvProductSearchMinimalOutDto>> searchActiveProductsByTextAndLimit(
            String searchTerm, int limit, String type) {
        return repository.searchActiveProductsByTextAndLimit(searchTerm, limit, type);
    }

    @Override
    public Mono<List<InvProductGridRowOutDto>> findActiveRowsForGrid() {
        return repository.findActiveRowsForGrid();
    }

    @Override
    public Mono<List<InvProductSearchMinimalOutDto>> findAllByIdIn(List<Integer> productIds) {
        return repository.findAllByIdIn(productIds);
    }

    @Override
    public Mono<List<InvProductSearchMinimalOutDto>> findAllByIdInAndTypeAndRecordStateIn(
            List<Integer> ids, InvTypeProductEnum type, List<CommonRecordStateEnum> recordStates) {
        return repository.findAllByIdInAndTypeAndRecordStateIn(ids, type, recordStates);
    }

    @Override
    public Mono<List<InvProductQtyOutDto>> findQtyGridRowsByTypeAndRecordStateIn(
            InvTypeProductEnum type, List<CommonRecordStateEnum> recordStates) {
        return repository.findQtyGridRowsByTypeAndRecordStateIn(type, recordStates);
    }
}
