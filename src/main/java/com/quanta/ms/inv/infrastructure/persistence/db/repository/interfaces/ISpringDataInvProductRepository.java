package com.quanta.ms.inv.infrastructure.persistence.db.repository.interfaces;

import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvProduct;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

@Repository
public interface ISpringDataInvProductRepository extends ReactiveCrudRepository<InvProduct, Integer> {

    Flux<InvProduct> findAllByRecordStateIn(Collection<String> recordStates);

    Mono<InvProduct> findByIdAndRecordStateIn(Integer id, Collection<String> recordStates);

    /**
     * Pessimistic lock via SELECT FOR UPDATE — used before mutating qty fields.
     * Complex JOINs and projections are handled in PgInvProductAdapter via DatabaseClient.
     */
    @Query("SELECT * FROM inv.inv_product WHERE id = :productId AND record_state = 'active' FOR UPDATE")
    Mono<InvProduct> findActiveForUpdate(Integer productId);
}
