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
@Table(name = "inv_product_bom", schema = "inv")
public class InvProductBom extends AuditableEntity {

    @Id
    private Integer id;

    @Column("product_id")
    private Integer productId;

    @Column("material_id")
    private Integer materialId;

    @Column("quantity")
    private BigDecimal quantity;
}
