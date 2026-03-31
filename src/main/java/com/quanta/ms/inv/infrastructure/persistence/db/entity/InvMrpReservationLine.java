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
@Table(name = "inv_mrp_reservation_line", schema = "inv")
public class InvMrpReservationLine extends AuditableEntity {

    @Id
    private Long id;

    @Column("ref_type")
    private String refType;

    @Column("ref_id")
    private Integer refId;

    @Column("product_id")
    private Integer productId;

    @Column("warehouse_id")
    private Integer warehouseId;

    @Column("location_id")
    private Integer locationId;

    @Column("qty_reserved")
    @Builder.Default
    private BigDecimal qtyReserved = BigDecimal.ZERO;

    @Column("qty_consumed")
    @Builder.Default
    private BigDecimal qtyConsumed = BigDecimal.ZERO;

    @Column("qty_released")
    @Builder.Default
    private BigDecimal qtyReleased = BigDecimal.ZERO;
}
