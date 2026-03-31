package com.quanta.ms.inv.infrastructure.persistence.db.entity;

import com.quanta.common.audit.snapshot.AuditableEntity;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "inv_user_inventory_rules", schema = "inv")
public class InvUserInventoryRules extends AuditableEntity {

    @Id
    private Integer id;

    @Column("user_id")
    private Integer userId;

    @Column("product_id")
    private Integer productId;

    @Column("min_stock_override")
    private Integer minStockOverride;

    @Column("max_stock_override")
    private Integer maxStockOverride;

    @Column("economic_order_quantity_override")
    private Integer economicOrderQuantityOverride;

    @Column("restock_time_days_override")
    private Integer restockTimeDaysOverride;
}
