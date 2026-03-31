package com.quanta.ms.inv.infrastructure.persistence.db.entity;

import com.quanta.common.audit.snapshot.AuditableEntity;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "inv_putaway_line", schema = "inv")
public class InvPutawayLine extends AuditableEntity {

    @Id
    private Integer id;

    @Column("putaway_doc_id")
    private Integer putawayDocId;

    @Column("product_id")
    private Integer productId;

    @Column("unit")
    private String unit;

    @Column("qty_total")
    private BigDecimal qtyTotal;

    @Column("qty_putaway")
    @Builder.Default
    private BigDecimal qtyPutaway = BigDecimal.ZERO;

    @Column("qty_received")
    private BigDecimal qtyReceived;

    @Column("default_warehouse_id")
    private Integer defaultWarehouseId;

    @Column("default_location_id")
    private Integer defaultLocationId;

    @Column("make_to_order")
    private Boolean makeToOrder;
}
