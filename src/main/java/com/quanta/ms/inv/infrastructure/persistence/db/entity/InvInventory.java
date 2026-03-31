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
@Table(name = "inv_inventory", schema = "inv")
public class InvInventory extends AuditableEntity {

    @Id
    private Integer id;

    @Column("product_id")
    private Integer productId;

    @Column("warehouse_id")
    private Integer warehouseId;

    @Column("quantity")
    private BigDecimal quantity;

    @Column("reserved")
    private BigDecimal reserved;

    @Column("in_transit")
    private BigDecimal inTransit;

    @Column("location_id")
    private Integer locationId;
}
