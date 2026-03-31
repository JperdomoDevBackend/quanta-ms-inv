package com.quanta.ms.inv.infrastructure.persistence.db.repository.interfaces;

import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvMrpReservationLine;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface ISpringDataInvMrpReservationLineRepository extends ReactiveCrudRepository<InvMrpReservationLine, Long> {

    Flux<InvMrpReservationLine> findAllByRefTypeAndRefIdAndRecordState(
            String refType, Integer refId, String recordState
    );

    Mono<InvMrpReservationLine> findByRefTypeAndRefIdAndProductIdAndWarehouseIdAndLocationIdAndRecordState(
            String refType, Integer refId, Integer productId, Integer warehouseId, Integer locationId, String recordState
    );

    /**
     * Lock all reservation lines for a given ref before mutation.
     * Returns a Flux so all matching rows are locked in a single query.
     */
    @Query("""
            SELECT * FROM inv.inv_mrp_reservation_line
            WHERE ref_type = :refType
              AND ref_id   = :refId
              AND record_state = :recordState
            FOR UPDATE
            """)
    Flux<InvMrpReservationLine> findAllByRefTypeAndRefIdAndRecordStateForUpdate(
            String refType, Integer refId, String recordState
    );
}
