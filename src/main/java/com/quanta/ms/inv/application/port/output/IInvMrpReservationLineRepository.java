package com.quanta.ms.inv.application.port.output;

import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvMrpReservationLine;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IInvMrpReservationLineRepository {
    Mono<InvMrpReservationLine> findById(Long id);
    Mono<InvMrpReservationLine> save(InvMrpReservationLine entity);
    Mono<List<InvMrpReservationLine>> saveAll(List<InvMrpReservationLine> entities);
    Mono<List<InvMrpReservationLine>> findAllByRefTypeAndRefIdAndRecordState(String refType, Integer refId, String recordState);
    Mono<InvMrpReservationLine> findByRefTypeAndRefIdAndProductIdAndWarehouseIdAndLocationIdAndRecordState(
            String refType, Integer refId, Integer productId, Integer warehouseId, Integer locationId, String recordState);
    Mono<InvMrpReservationLine> update(InvMrpReservationLine entity);
}
