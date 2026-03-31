package com.quanta.ms.inv.infrastructure.persistence.db.entity;

import com.quanta.common.audit.snapshot.AuditableEntity;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Table(name = "inv_inventory_movement", schema = "inv")
public class InvInventoryMovement extends AuditableEntity {

    @Id
    private Integer id;

    @Column("inventory_id")
    private Integer inventoryId;

    @Column("movement_type")
    private String movementType;

    @Column("quantity")
    private BigDecimal quantity;

    @Column("movement_date")
    private LocalDateTime movementDate;

    @Column("reference")
    private String reference;

    @Column("destination_warehouse_id")
    private Integer destinationWarehouseId;

    @Column("lot_number")
    private String lotNumber;

    @Column("serial_number")
    private String serialNumber;

    @Column("expiration_date")
    private LocalDate expirationDate;
}
