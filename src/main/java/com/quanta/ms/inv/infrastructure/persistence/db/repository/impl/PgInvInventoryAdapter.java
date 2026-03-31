package com.quanta.ms.inv.infrastructure.persistence.db.repository.impl;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.domain.reference.enums.common.CommonRecordStateEnum;
import com.quanta.ms.inv.application.dto.in.FindAvailablePositionsInDto;
import com.quanta.ms.inv.application.dto.out.InvInventoryAvailablePositionOutDto;
import com.quanta.ms.inv.application.dto.out.InvInventoryPositionsOutDto;
import com.quanta.ms.inv.application.dto.out.InvInventoryProductPositionsOutDto;
import com.quanta.ms.inv.application.port.output.IInvInventoryRepository;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvInventory;
import com.quanta.ms.inv.infrastructure.persistence.db.repository.interfaces.ISpringDataInvInventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class PgInvInventoryAdapter implements IInvInventoryRepository {

    private final ISpringDataInvInventoryRepository springDataRepo;
    private final DatabaseClient databaseClient;

    @Override
    public Mono<InvInventory> findById(Integer id) {
        return springDataRepo.findById(id);
    }

    @Override
    public Mono<List<InvInventory>> findAllByRecordStateIn(List<String> recordStates) {
        return springDataRepo.findAllByRecordStateIn(recordStates).collectList();
    }

    @Override
    public Mono<InvInventory> findByIdAndRecordStateIn(Integer id, List<String> recordStates) {
        return springDataRepo.findByIdAndRecordStateIn(id, recordStates);
    }

    @Override
    public Mono<InvInventory> save(InvInventory entity) {
        return springDataRepo.save(entity);
    }

    @Override
    public Mono<InvInventory> update(InvInventory entity) {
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
    public Mono<InvInventory> findActiveForUpdate(Integer productId, Integer warehouseId, Integer locationId) {
        return springDataRepo.findActiveForUpdate(productId, warehouseId, locationId);
    }

    @Override
    public Mono<InvInventoryProductPositionsOutDto> findProductPositionQtyByProductIdAndRecordStateIn(
            Integer productId, List<CommonRecordStateEnum> recordStates) {
        String[] states = recordStates.stream()
                .map(s -> s.name().toLowerCase())
                .toArray(String[]::new);
        return databaseClient.sql("""
                        SELECT
                            i.product_id                                                AS product_id,
                            p.code                                                      AS product_code,
                            p.name                                                      AS product_name,
                            p.estimated_unit_price                                      AS estimated_unit_price,
                            COALESCE(i.warehouse_id, l.warehouse_id)                   AS warehouse_id,
                            w.name                                                      AS warehouse_name,
                            i.location_id                                               AS location_id,
                            l.name                                                      AS location_name,
                            (regexp_replace(COALESCE(i.in_transit,0)::text,'\\.?0+$','')
                             || ' ' || COALESCE(p.unit,''))                             AS in_transit_qty_unit,
                            (regexp_replace(COALESCE(i.reserved,0)::text,'\\.?0+$','')
                             || ' ' || COALESCE(p.unit,''))                             AS committed_qty_unit,
                            (regexp_replace((COALESCE(i.quantity,0)-COALESCE(i.reserved,0))::text,'\\.?0+$','')
                             || ' ' || COALESCE(p.unit,''))                             AS available_qty_unit
                        FROM inv.inv_inventory i
                        JOIN inv.inv_product  p ON p.id = i.product_id
                        LEFT JOIN inv.inv_location  l ON l.id = i.location_id
                        LEFT JOIN inv.inv_warehouse w ON w.id = COALESCE(i.warehouse_id, l.warehouse_id)
                        WHERE i.product_id = :productId
                          AND LOWER(i.record_state) = ANY(:recordStates)
                          AND (COALESCE(i.quantity,0)<>0
                            OR COALESCE(i.reserved,0)<>0
                            OR COALESCE(i.in_transit,0)<>0)
                        ORDER BY w.name, l.name,
                                 (COALESCE(i.quantity,0)-COALESCE(i.reserved,0)) DESC,
                                 COALESCE(i.reserved,0) DESC,
                                 COALESCE(i.in_transit,0) DESC,
                                 COALESCE(i.warehouse_id, l.warehouse_id),
                                 i.location_id
                        """)
                .bind("productId", productId)
                .bind("recordStates", states)
                .map((row, meta) -> new InvInventoryPositionsOutDto(
                        row.get("warehouse_id", Integer.class),
                        row.get("warehouse_name", String.class),
                        row.get("location_id", Integer.class),
                        row.get("location_name", String.class),
                        row.get("in_transit_qty_unit", String.class),
                        row.get("committed_qty_unit", String.class),
                        row.get("available_qty_unit", String.class)
                ))
                .all()
                .collectList()
                .flatMap(items -> databaseClient.sql("""
                                SELECT p.id, p.code, p.name, p.estimated_unit_price
                                FROM inv.inv_product p WHERE p.id = :productId
                                """)
                        .bind("productId", productId)
                        .map((row, meta) -> new InvInventoryProductPositionsOutDto(
                                row.get("id", Integer.class),
                                row.get("code", String.class),
                                row.get("name", String.class),
                                row.get("estimated_unit_price", BigDecimal.class),
                                items
                        ))
                        .one());
    }

    @Override
    public Mono<List<InvInventoryAvailablePositionOutDto>> findAvailablePositionsByProductIds(
            FindAvailablePositionsInDto dto) {
        String[] states = dto.recordStates().stream()
                .map(s -> s.name().toLowerCase())
                .toArray(String[]::new);
        Integer[] productIds = dto.productIds().toArray(new Integer[0]);

        DatabaseClient.GenericExecuteSpec spec = databaseClient.sql("""
                        SELECT i.product_id   AS product_id,
                               i.warehouse_id AS warehouse_id,
                               i.location_id  AS location_id,
                               i.quantity     AS quantity,
                               i.reserved     AS reserved,
                               (COALESCE(i.quantity,0) - COALESCE(i.reserved,0)) AS available
                        FROM inv.inv_inventory i
                        WHERE i.product_id = ANY(:productIds)
                          AND (:warehouseId::int IS NULL OR i.warehouse_id = :warehouseId)
                          AND LOWER(i.record_state) = ANY(:recordStates)
                          AND (COALESCE(i.quantity,0) - COALESCE(i.reserved,0)) > 0
                        ORDER BY i.product_id, available DESC, i.warehouse_id, i.location_id
                        """)
                .bind("productIds", productIds)
                .bind("recordStates", states);

        if (dto.warehouseId() != null) {
            spec = spec.bind("warehouseId", dto.warehouseId());
        } else {
            spec = spec.bindNull("warehouseId", Integer.class);
        }

        return spec.map((row, meta) -> new InvInventoryAvailablePositionOutDto(
                        row.get("product_id", Integer.class),
                        row.get("warehouse_id", Integer.class),
                        row.get("location_id", Integer.class),
                        row.get("quantity", BigDecimal.class),
                        row.get("reserved", BigDecimal.class),
                        row.get("available", BigDecimal.class)
                ))
                .all()
                .collectList();
    }

    @Override
    public Mono<List<InvInventory>> findAllByProductIdAndRecordState(Integer productId, String recordState) {
        return springDataRepo.findAllByProductIdAndRecordState(productId, recordState).collectList();
    }

    @Override
    public Mono<InvInventory> saveOrUpdate(InvInventory entity) {
        return springDataRepo.save(entity);
    }
}
