package com.quanta.ms.inv.infrastructure.persistence.db.repository.impl;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.ms.inv.application.dto.out.InvLocationWarehouseOutDto;
import com.quanta.ms.inv.application.dto.out.InvLocationWarehouseStockOutDto;
import com.quanta.ms.inv.application.port.output.IInvLocationRepository;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvLocation;
import com.quanta.ms.inv.infrastructure.persistence.db.repository.interfaces.ISpringDataInvLocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class PgInvLocationAdapter implements IInvLocationRepository {

    private final ISpringDataInvLocationRepository springDataRepo;
    private final DatabaseClient databaseClient;

    @Override
    public Mono<InvLocation> findById(Integer id) {
        return springDataRepo.findById(id);
    }

    @Override
    public Mono<List<InvLocation>> findAllByRecordStateIn(List<String> recordStates) {
        return springDataRepo.findAllByRecordStateIn(recordStates).collectList();
    }

    @Override
    public Mono<InvLocation> findByIdAndRecordStateIn(Integer id, List<String> recordStates) {
        return springDataRepo.findByIdAndRecordStateIn(id, recordStates);
    }

    @Override
    public Mono<InvLocation> save(InvLocation entity) {
        return springDataRepo.save(entity);
    }

    @Override
    public Mono<InvLocation> update(InvLocation entity) {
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
    public Mono<List<InvLocationWarehouseOutDto>> findAllLocationWarehousesActive(List<String> recordStates) {
        return databaseClient.sql("""
                        SELECT l.id        AS id_location,
                               l.code      AS code_location,
                               l.name      AS name_location,
                               w.id        AS warehouse_id,
                               w.code      AS code_warehouse,
                               w.name      AS name_warehouse
                        FROM inv.inv_location l
                        JOIN inv.inv_warehouse w ON w.id = l.warehouse_id
                        WHERE l.is_active  = true
                          AND w.is_active  = true
                          AND l.record_state = ANY(:recordStates)
                          AND w.record_state = ANY(:recordStates)
                        ORDER BY w.name, l.name
                        """)
                .bind("recordStates", recordStates.toArray(new String[0]))
                .map((row, meta) -> new InvLocationWarehouseOutDto(
                        row.get("id_location", Integer.class),
                        row.get("code_location", String.class),
                        row.get("name_location", String.class),
                        row.get("warehouse_id", Integer.class),
                        row.get("code_warehouse", String.class),
                        row.get("name_warehouse", String.class)
                ))
                .all()
                .collectList();
    }

    @Override
    public Mono<List<InvLocationWarehouseStockOutDto>> findLocationWarehouseStockAvailableByProduct(Integer productId) {
        return databaseClient.sql("""
                        SELECT l.id    AS id_location,
                               l.code  AS code_location,
                               l.name  AS name_location,
                               w.id    AS warehouse_id,
                               w.code  AS code_warehouse,
                               w.name  AS name_warehouse,
                               COALESCE(i.quantity, 0)  AS quantity,
                               COALESCE(i.reserved, 0)  AS reserved,
                               (COALESCE(i.quantity, 0) - COALESCE(i.reserved, 0)) AS available
                        FROM inv.inv_inventory i
                        JOIN inv.inv_location  l ON l.id = i.location_id
                        JOIN inv.inv_warehouse w ON w.id = i.warehouse_id
                        WHERE i.product_id    = :productId
                          AND i.record_state  = 'active'
                          AND l.record_state  = 'active'
                          AND w.record_state  = 'active'
                          AND (COALESCE(i.quantity, 0) - COALESCE(i.reserved, 0)) > 0
                        ORDER BY w.name, l.name
                        """)
                .bind("productId", productId)
                .map((row, meta) -> new InvLocationWarehouseStockOutDto(
                        row.get("id_location", Integer.class),
                        row.get("code_location", String.class),
                        row.get("name_location", String.class),
                        row.get("warehouse_id", Integer.class),
                        row.get("code_warehouse", String.class),
                        row.get("name_warehouse", String.class),
                        row.get("quantity", BigDecimal.class),
                        row.get("reserved", BigDecimal.class),
                        row.get("available", BigDecimal.class)
                ))
                .all()
                .collectList();
    }

    @Override
    public Mono<List<InvLocationWarehouseStockOutDto>> findLocationWarehouseStockAvailableByProductAndWarehouse(
            Integer productId, Integer warehouseId) {
        return databaseClient.sql("""
                        SELECT l.id    AS id_location,
                               l.code  AS code_location,
                               l.name  AS name_location,
                               w.id    AS warehouse_id,
                               w.code  AS code_warehouse,
                               w.name  AS name_warehouse,
                               COALESCE(i.quantity, 0)  AS quantity,
                               COALESCE(i.reserved, 0)  AS reserved,
                               (COALESCE(i.quantity, 0) - COALESCE(i.reserved, 0)) AS available
                        FROM inv.inv_inventory i
                        JOIN inv.inv_location  l ON l.id = i.location_id
                        JOIN inv.inv_warehouse w ON w.id = i.warehouse_id
                        WHERE i.product_id   = :productId
                          AND i.warehouse_id = :warehouseId
                          AND l.warehouse_id = :warehouseId
                          AND i.record_state = 'active'
                          AND l.record_state = 'active'
                          AND w.record_state = 'active'
                          AND (COALESCE(i.quantity, 0) - COALESCE(i.reserved, 0)) > 0
                        ORDER BY l.name
                        """)
                .bind("productId", productId)
                .bind("warehouseId", warehouseId)
                .map((row, meta) -> new InvLocationWarehouseStockOutDto(
                        row.get("id_location", Integer.class),
                        row.get("code_location", String.class),
                        row.get("name_location", String.class),
                        row.get("warehouse_id", Integer.class),
                        row.get("code_warehouse", String.class),
                        row.get("name_warehouse", String.class),
                        row.get("quantity", BigDecimal.class),
                        row.get("reserved", BigDecimal.class),
                        row.get("available", BigDecimal.class)
                ))
                .all()
                .collectList();
    }
}
