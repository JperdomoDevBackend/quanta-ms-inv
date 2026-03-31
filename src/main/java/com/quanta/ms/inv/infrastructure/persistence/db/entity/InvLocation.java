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
@Table(name = "inv_location", schema = "inv")
public class InvLocation extends AuditableEntity {

    @Id
    private Integer id;

    @Column("warehouse_id")
    private Integer warehouseId;

    @Column("code")
    private String code;

    @Column("name")
    private String name;

    @Column("description")
    private String description;

    @Column("is_active")
    private Boolean isActive;
}
