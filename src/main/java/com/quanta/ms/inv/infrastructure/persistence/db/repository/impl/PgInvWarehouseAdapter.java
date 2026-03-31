package com.quanta.ms.inv.infrastructure.persistence.db.repository.impl;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.ms.inv.application.dto.out.InvWarehouseAvailableOutDto;
import com.quanta.ms.inv.application.port.output.IInvWarehouseRepository;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvWarehouse;
import com.quanta.ms.inv.infrastructure.persistence.db.repository.interfaces.ISpringDataInvWarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class PgInvWarehouseAdapter implements IInvWarehouseRepository {

    private final ISpringDataInvWarehouseRepository springDataRepo;
    private final DatabaseClient databaseClient;

    @Override
    public Mono<InvWarehouse> findById(Integer id) {
        return springDataRepo.findById(id);
    }

    @Override
    public Mono<List<InvWarehouse>> findAllByRecordStateIn(List<String> recordStates) {
        return springDataRepo.findAllByRecordStateIn(recordStates).collectList();
    }

    @Override
    public Mono<InvWarehouse> findByIdAndRecordStateIn(Integer id, List<String> recordStates) {
        return springDataRepo.findByIdAndRecordStateIn(id, recordStates);
    }

    @Override
    public Mono<InvWarehouse> save(InvWarehouse entity) {
        return springDataRepo.save(entity);
    }

    @Override
    public Mono<InvWarehouse> update(InvWarehouse entity) {
        return springDataRepo.save(entity);
    }

    @Override
    public Mono<Void> deleteById(Integer id) {
        return springDataRepo.findById(id)
                .flatMap(e -> {
                    e.setRecordState(RecordStateEnum.DELETED.getValue());
                    return springDataRepo.save(e);
                })
                .then();
    }

    @Override
    public Mono<InvWarehouseAvailableOutDto> findWarehousesAvailableByProduct(Integer materialProductId) {
        return databaseClient.sql("""
                        SELECT i.warehouse_id,
                               SUM(COALESCE(i.quantity, 0) - COALESCE(i.reserved, 0)) AS available
                        FROM inv.inv_inventory i
                        WHERE i.product_id = :productId
                          AND LOWER(i.record_state) = 'active'
                        GROUP BY i.warehouse_id
                        HAVING SUM(COALESCE(i.quantity, 0) - COALESCE(i.reserved, 0)) > 0
                        ORDER BY available DESC
                        LIMIT 1
                        """)
                .bind("productId", materialProductId)
                .map((row, meta) -> new InvWarehouseAvailableOutDto(
                        row.get("warehouse_id", Integer.class),
                        row.get("available", BigDecimal.class)
                ))
                .one();
    }
}
