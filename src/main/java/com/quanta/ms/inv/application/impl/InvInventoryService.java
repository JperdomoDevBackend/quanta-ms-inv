package com.quanta.ms.inv.application.impl;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.common.exception.exceptions.ApplicationException;
import com.quanta.domain.reference.enums.common.CommonRecordStateEnum;
import com.quanta.ms.inv.application.dto.in.FindAvailablePositionsInDto;
import com.quanta.ms.inv.application.dto.in.command.InvInventoryMoveBatchInDto;
import com.quanta.ms.inv.application.dto.in.create.CreateInvInventoryInDto;
import com.quanta.ms.inv.application.dto.in.putaway.ApplyPutawayBatchInDto;
import com.quanta.ms.inv.application.dto.in.putaway.ApplyPutawayLineInDto;
import com.quanta.ms.inv.application.dto.in.putaway.ApplyReceivePutawayInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvInventoryInDto;
import com.quanta.ms.inv.application.dto.out.InvInventoryAvailablePositionOutDto;
import com.quanta.ms.inv.application.dto.out.InvInventoryProductPositionsOutDto;
import com.quanta.ms.inv.application.port.interactor.IInvInventoryService;
import com.quanta.ms.inv.application.port.interactor.IInventoryLedgerTxService;
import com.quanta.ms.inv.application.port.output.IInvInventoryRepository;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvInventory;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class InvInventoryService implements IInvInventoryService {

    private final IInvInventoryRepository repository;
    private final IInventoryLedgerTxService inventoryLedgerTxService;

    @Override
    public Mono<InvInventory> save(CreateInvInventoryInDto dto) {
        InvInventory entity = new InvInventory();
        entity.setProductId(dto.productId());
        entity.setWarehouseId(dto.warehouseId());
        entity.setLocationId(dto.locationId());
        entity.setQuantity(dto.quantity());
        entity.setReserved(dto.reserved());
        entity.setInTransit(dto.inTransit());
        return repository.save(entity);
    }

    @Override
    public Mono<InvInventory> update(UpdateInvInventoryInDto dto) {
        return repository.findById(dto.id())
                .switchIfEmpty(Mono.error(new ApplicationException(
                        ErrorInvEnum.ERROR_NOT_FOUND.getMessage() + " " + dto.id(),
                        ErrorInvEnum.ERROR_NOT_FOUND.getCode(),
                        HttpStatus.NOT_FOUND)))
                .flatMap(existing -> {
                    existing.setProductId(dto.productId());
                    existing.setWarehouseId(dto.warehouseId());
                    existing.setLocationId(dto.locationId());
                    existing.setQuantity(dto.quantity());
                    existing.setReserved(dto.reserved());
                    existing.setInTransit(dto.inTransit());
                    existing.setLastUpdate(LocalDateTime.now());
                    return repository.update(existing);
                });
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
    @Transactional(readOnly = true)
    public Mono<List<InvInventory>> findAllByRecordStateIn(List<String> recordStates) {
        return repository.findAllByRecordStateIn(recordStates);
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<InvInventory> findByIdAndRecordStateIn(Integer id, List<String> recordStates) {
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
    @Transactional(readOnly = true)
    public Mono<InvInventoryProductPositionsOutDto> findProductPositionQtyByProductIdAndRecordStateIn(
            Integer productId, List<CommonRecordStateEnum> recordStates) {
        return repository.findProductPositionQtyByProductIdAndRecordStateIn(productId, recordStates);
    }

    @Override
    public Mono<Void> moveBatch(InvInventoryMoveBatchInDto dto) {
        return inventoryLedgerTxService.moveBatch(dto);
    }

    @Override
    public Mono<Void> applyPutAwayLine(ApplyPutawayLineInDto dto) {
        return inventoryLedgerTxService.applyPutawayLine(dto);
    }

    @Override
    public Mono<Void> applyPutAwayBatch(ApplyPutawayBatchInDto dto) {
        return inventoryLedgerTxService.applyPutAwayBatch(dto);
    }

    @Override
    public Mono<Void> receivePutawayLine(ApplyReceivePutawayInDto dto) {
        return inventoryLedgerTxService.receivePutawayLine(dto);
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<List<InvInventoryAvailablePositionOutDto>> findAvailablePositions(FindAvailablePositionsInDto dto) {
        return repository.findAvailablePositionsByProductIds(dto);
    }
}
