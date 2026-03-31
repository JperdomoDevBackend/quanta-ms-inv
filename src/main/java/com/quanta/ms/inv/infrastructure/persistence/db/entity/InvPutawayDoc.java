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
@Table(name = "inv_putaway_doc", schema = "inv")
public class InvPutawayDoc extends AuditableEntity {

    @Id
    private Integer id;

    @Column("ref_type")
    private String refType;

    @Column("ref_id")
    private Integer refId;

    @Column("ref_code")
    private String refCode;

    @Column("notes")
    private String notes;

    @Column("status")
    private String status;

    @Column("staging_warehouse_id")
    private Integer stagingWarehouseId;

    @Column("staging_location_id")
    private Integer stagingLocationId;
}
