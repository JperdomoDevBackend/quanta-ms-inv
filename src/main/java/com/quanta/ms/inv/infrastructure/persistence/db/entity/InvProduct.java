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
@Table(name = "inv_product", schema = "inv")
public class InvProduct extends AuditableEntity {

    @Id
    private Integer id;

    @Column("base_product_id")
    private Integer baseProductId;

    @Column("code")
    private String code;

    @Column("name")
    private String name;

    @Column("description")
    private String description;

    @Column("type")
    private String type;

    @Column("unit")
    private String unit;

    @Column("currency")
    private String currency;

    @Column("estimated_unit_price")
    private BigDecimal estimatedUnitPrice;

    @Column("location_id")
    private Integer locationId;

    @Column("is_active")
    private Boolean isActive;

    @Column("is_variant")
    private Boolean isVariant;

    @Column("quantity")
    private BigDecimal quantity;

    @Column("available_quantity")
    private BigDecimal availableQuantity;

    @Column("committed_quantity")
    private BigDecimal committedQuantity;

    @Column("in_transit_quantity")
    private BigDecimal inTransitQuantity;

    @Column("min_stock")
    private BigDecimal minStock;

    @Column("max_stock")
    private BigDecimal maxStock;

    @Column("valuation_method")
    private String valuationMethod;

    @Column("production_model")
    private String productionModel;

    @Column("product_line_id")
    private Integer productLineId;

    @Column("economic_order_quantity")
    private BigDecimal economicOrderQuantity;
}
