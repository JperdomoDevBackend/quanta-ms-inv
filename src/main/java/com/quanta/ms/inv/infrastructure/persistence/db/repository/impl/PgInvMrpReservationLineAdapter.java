package com.quanta.ms.inv.infrastructure.persistence.db.repository.impl;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.ms.inv.application.port.output.IInvMrpReservationLineRepository;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvMrpReservationLine;
import com.quanta.ms.inv.infrastructure.persistence.db.repository.interfaces.ISpringDataInvMrpReservationLineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class PgInvMrpReservationLineAdapter implements IInvMrpReservationLineRepository {

    private final ISpringDataInvMrpReservationLineRepository springDataRepo;

    @Override
    public Mono<InvMrpReservationLine> findById(Long id) {
        return springDataRepo.findById(id);
    }

    @Override
    public Mono<InvMrpReservationLine> save(InvMrpReservationLine entity) {
        return springDataRepo.save(entity);
    }

    @Override
    public Mono<List<InvMrpReservationLine>> saveAll(List<InvMrpReservationLine> entities) {
        return springDataRepo.saveAll(entities).collectList();
    }

    @Override
    public Mono<List<InvMrpReservationLine>> findAllByRefTypeAndRefIdAndRecordState(
            String refType, Integer refId, String recordState) {
        return springDataRepo.findAllByRefTypeAndRefIdAndRecordState(refType, refId, recordState)
                .collectList();
    }

    @Override
    public Mono<InvMrpReservationLine> findByRefTypeAndRefIdAndProductIdAndWarehouseIdAndLocationIdAndRecordState(
            String refType, Integer refId, Integer productId, Integer warehouseId, Integer locationId,
            String recordState) {
        return springDataRepo.findByRefTypeAndRefIdAndProductIdAndWarehouseIdAndLocationIdAndRecordState(
                refType, refId, productId, warehouseId, locationId, recordState);
    }

    @Override
    public Mono<InvMrpReservationLine> update(InvMrpReservationLine entity) {
        return springDataRepo.save(entity);
    }
}
