package com.quanta.ms.inv.infrastructure.persistence.db.repository.impl;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.domain.reference.enums.common.CommonRecordStateEnum;
import com.quanta.domain.reference.enums.inv.InvTypeProductEnum;
import com.quanta.ms.inv.application.dto.out.InvProductGridRowOutDto;
import com.quanta.ms.inv.application.dto.out.InvProductQtyOutDto;
import com.quanta.ms.inv.application.dto.out.InvProductSearchMinimalOutDto;
import com.quanta.ms.inv.application.port.output.IInvProductRepository;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvProduct;
import com.quanta.ms.inv.infrastructure.persistence.db.repository.interfaces.ISpringDataInvProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class PgInvProductAdapter implements IInvProductRepository {

    private final ISpringDataInvProductRepository springDataRepo;
    private final DatabaseClient databaseClient;

    @Override
    public Mono<InvProduct> findById(Integer id) {
        return springDataRepo.findById(id);
    }

    @Override
    public Mono<List<InvProduct>> findAllByRecordStateIn(List<String> recordStates) {
        return springDataRepo.findAllByRecordStateIn(recordStates).collectList();
    }

    @Override
    public Mono<InvProduct> findByIdAndRecordStateIn(Integer id, List<String> recordStates) {
        return springDataRepo.findByIdAndRecordStateIn(id, recordStates);
    }

    @Override
    public Mono<InvProduct> save(InvProduct entity) {
        return springDataRepo.save(entity);
    }

    @Override
    public Mono<InvProduct> update(InvProduct entity) {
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
    public Mono<InvProduct> findActiveForUpdate(Integer productId) {
        return springDataRepo.findActiveForUpdate(productId);
    }

    @Override
    public Mono<List<InvProductSearchMinimalOutDto>> searchActiveProductsByTextAndLimit(
            String searchTerm, int limit, String type) {
        return databaseClient.sql("""
                        SELECT p.id                     AS id,
                               p.name                   AS name,
                               p.code                   AS code,
                               p.description            AS description,
                               p.unit                   AS unit,
                               p.estimated_unit_price   AS estimated_unit_price,
                               p.location_id            AS location_id,
                               l.warehouse_id           AS warehouse_id
                        FROM inv.inv_product p
                        LEFT JOIN inv.inv_location l ON l.id = p.location_id
                        WHERE LOWER(p.record_state) = 'active'
                          AND (:type IS NULL OR BTRIM(:type) = '' OR p.type = :type)
                          AND (:searchTerm IS NULL OR BTRIM(:searchTerm) = ''
                               OR (COALESCE(p.name,'') || ' ' || COALESCE(p.description,'') || ' ' ||
                                   COALESCE(p.code,'')) ILIKE ('%' || :searchTerm || '%'))
                        ORDER BY p.name
                        LIMIT :limit
                        """)
                .bind("searchTerm", searchTerm == null ? "" : searchTerm)
                .bind("limit", limit)
                .bind("type", type == null ? "" : type)
                .map((row, meta) -> new InvProductSearchMinimalOutDto(
                        row.get("id", Integer.class),
                        row.get("name", String.class),
                        row.get("code", String.class),
                        row.get("description", String.class),
                        row.get("unit", String.class),
                        row.get("estimated_unit_price", BigDecimal.class),
                        row.get("location_id", Integer.class),
                        row.get("warehouse_id", Integer.class)
                ))
                .all()
                .collectList();
    }

    @Override
    public Mono<List<InvProductGridRowOutDto>> findActiveRowsForGrid() {
        return databaseClient.sql("""
                        SELECT p.id                       AS id,
                               p.base_product_id          AS base_product_id,
                               p.code                     AS code,
                               p.name                     AS name,
                               p.description              AS description,
                               p.type                     AS type,
                               p.unit                     AS unit,
                               p.currency                 AS currency,
                               p.estimated_unit_price     AS estimated_unit_price,
                               (p.currency || p.estimated_unit_price::text) AS value_estimated_price,
                               p.location_id              AS location_id,
                               COALESCE(l.description,'') AS default_location,
                               p.is_active                AS is_active,
                               p.is_variant               AS is_variant,
                               p.quantity                 AS quantity,
                               p.available_quantity       AS available_quantity,
                               p.committed_quantity       AS committed_quantity,
                               p.in_transit_quantity      AS in_transit_quantity,
                               p.min_stock                AS min_stock,
                               p.max_stock                AS max_stock,
                               p.valuation_method         AS valuation_method,
                               p.production_model         AS production_model,
                               p.product_line_id          AS product_line_id,
                               p.economic_order_quantity  AS economic_order_quantity
                        FROM inv.inv_product p
                        LEFT JOIN inv.inv_location l ON p.location_id = l.id
                        WHERE p.record_state = 'active'
                        ORDER BY p.id
                        """)
                .map((row, meta) -> new InvProductGridRowOutDto(
                        row.get("id", Integer.class),
                        row.get("base_product_id", Integer.class),
                        row.get("code", String.class),
                        row.get("name", String.class),
                        row.get("description", String.class),
                        row.get("type", String.class),
                        row.get("unit", String.class),
                        row.get("currency", String.class),
                        row.get("estimated_unit_price", BigDecimal.class),
                        row.get("value_estimated_price", String.class),
                        row.get("location_id", Integer.class),
                        row.get("default_location", String.class),
                        row.get("is_active", Boolean.class),
                        row.get("is_variant", Boolean.class),
                        row.get("quantity", BigDecimal.class),
                        row.get("available_quantity", BigDecimal.class),
                        row.get("committed_quantity", BigDecimal.class),
                        row.get("in_transit_quantity", BigDecimal.class),
                        row.get("min_stock", BigDecimal.class),
                        row.get("max_stock", BigDecimal.class),
                        row.get("valuation_method", String.class),
                        row.get("production_model", String.class),
                        row.get("product_line_id", Integer.class),
                        row.get("economic_order_quantity", BigDecimal.class)
                ))
                .all()
                .collectList();
    }

    @Override
    public Mono<List<InvProductSearchMinimalOutDto>> findAllByIdIn(List<Integer> productIds) {
        return databaseClient.sql("""
                        SELECT p.id                     AS id,
                               p.name                   AS name,
                               p.code                   AS code,
                               p.description            AS description,
                               p.unit                   AS unit,
                               p.estimated_unit_price   AS estimated_unit_price,
                               p.location_id            AS location_id,
                               l.warehouse_id           AS warehouse_id
                        FROM inv.inv_product p
                        LEFT JOIN inv.inv_location l ON l.id = p.location_id
                        WHERE p.id = ANY(:productIds)
                        ORDER BY p.name
                        """)
                .bind("productIds", productIds.toArray(new Integer[0]))
                .map((row, meta) -> new InvProductSearchMinimalOutDto(
                        row.get("id", Integer.class),
                        row.get("name", String.class),
                        row.get("code", String.class),
                        row.get("description", String.class),
                        row.get("unit", String.class),
                        row.get("estimated_unit_price", BigDecimal.class),
                        row.get("location_id", Integer.class),
                        row.get("warehouse_id", Integer.class)
                ))
                .all()
                .collectList();
    }

    @Override
    public Mono<List<InvProductSearchMinimalOutDto>> findAllByIdInAndTypeAndRecordStateIn(
            List<Integer> ids, InvTypeProductEnum type, List<CommonRecordStateEnum> recordStates) {
        String typeStr = type == null ? "" : type.name();
        String[] states = recordStates.stream()
                .map(s -> s.name().toLowerCase())
                .toArray(String[]::new);
        return databaseClient.sql("""
                        SELECT p.id                     AS id,
                               p.name                   AS name,
                               p.code                   AS code,
                               p.description            AS description,
                               p.unit                   AS unit,
                               p.estimated_unit_price   AS estimated_unit_price,
                               p.location_id            AS location_id,
                               l.warehouse_id           AS warehouse_id
                        FROM inv.inv_product p
                        LEFT JOIN inv.inv_location l ON l.id = p.location_id
                        WHERE p.id = ANY(:ids)
                          AND (:type IS NULL OR BTRIM(:type) = '' OR p.type = :type)
                          AND LOWER(p.record_state) = ANY(:recordStates)
                        ORDER BY p.name
                        """)
                .bind("ids", ids.toArray(new Integer[0]))
                .bind("type", typeStr)
                .bind("recordStates", states)
                .map((row, meta) -> new InvProductSearchMinimalOutDto(
                        row.get("id", Integer.class),
                        row.get("name", String.class),
                        row.get("code", String.class),
                        row.get("description", String.class),
                        row.get("unit", String.class),
                        row.get("estimated_unit_price", BigDecimal.class),
                        row.get("location_id", Integer.class),
                        row.get("warehouse_id", Integer.class)
                ))
                .all()
                .collectList();
    }

    @Override
    public Mono<List<InvProductQtyOutDto>> findQtyGridRowsByTypeAndRecordStateIn(
            InvTypeProductEnum type, List<CommonRecordStateEnum> recordStates) {
        String typeStr = type == null ? "" : type.name();
        String[] states = recordStates.stream()
                .map(s -> s.name().toLowerCase())
                .toArray(String[]::new);
        return databaseClient.sql("""
                        SELECT p.id          AS id,
                               p.code        AS code,
                               p.name        AS name,
                               p.description AS description,
                               (regexp_replace(COALESCE(p.in_transit_quantity,0)::text,'\\\\\\.?0+$','')
                                || ' ' || COALESCE(p.unit,'')) AS in_transit_qty_unit,
                               (regexp_replace(COALESCE(p.committed_quantity,0)::text,'\\\\\\.?0+$','')
                                || ' ' || COALESCE(p.unit,'')) AS committed_qty_unit,
                               (regexp_replace(COALESCE(p.available_quantity,0)::text,'\\\\\\.?0+$','')
                                || ' ' || COALESCE(p.unit,'')) AS available_qty_unit,
                               p.estimated_unit_price          AS estimated_unit_price
                        FROM inv.inv_product p
                        WHERE (:type IS NULL OR BTRIM(:type) = '' OR p.type = :type)
                          AND LOWER(p.record_state) = ANY(:recordStates)
                        ORDER BY p.id
                        """)
                .bind("type", typeStr)
                .bind("recordStates", states)
                .map((row, meta) -> new InvProductQtyOutDto(
                        row.get("id", Integer.class),
                        row.get("code", String.class),
                        row.get("name", String.class),
                        row.get("description", String.class),
                        row.get("in_transit_qty_unit", String.class),
                        row.get("committed_qty_unit", String.class),
                        row.get("available_qty_unit", String.class),
                        row.get("estimated_unit_price", BigDecimal.class)
                ))
                .all()
                .collectList();
    }
}
