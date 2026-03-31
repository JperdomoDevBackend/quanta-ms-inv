package com.quanta.ms.inv.infrastructure.persistence.db.repository.interfaces;

import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvInventory;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

@Repository
public interface ISpringDataInvInventoryRepository extends ReactiveCrudRepository<InvInventory, Integer> {

    Flux<InvInventory> findAllByRecordStateIn(Collection<String> recordStates);

    Mono<InvInventory> findByIdAndRecordStateIn(Integer id, Collection<String> recordStates);

    Flux<InvInventory> findAllByProductIdAndRecordState(Integer productId, String recordState);

    @Query("""
            SELECT * FROM inv.inv_inventory
            WHERE product_id = :productId
              AND warehouse_id = :warehouseId
              AND location_id = :locationId
              AND record_state = 'active'
            FOR UPDATE
            """)
    Mono<InvInventory> findActiveForUpdate(Integer productId, Integer warehouseId, Integer locationId);
}