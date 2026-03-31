package com.quanta.ms.inv.domain.mappers;

import com.quanta.ms.inv.application.dto.in.create.CreateInvInventoryInDto;
import com.quanta.ms.inv.application.dto.in.create.CreateInvInventoryMovementInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvInventoryInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvInventoryMovementInDto;
import com.quanta.ms.inv.application.dto.out.InvInventoryMovementOutDto;
import com.quanta.ms.inv.application.dto.out.InvInventoryOutDto;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvInventory;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvInventoryMovement;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IInvInventoryMapper {

    @Mapping(target = "id", ignore = true)
    InvInventory toDomain(CreateInvInventoryInDto dto);

    InvInventory toDomain(UpdateInvInventoryInDto dto);

    InvInventoryOutDto toOutDto(InvInventory entity);

    List<InvInventoryOutDto> toResponseList(List<InvInventory> entities);

    @Mapping(target = "id", ignore = true)
    InvInventoryMovement toMovementDomain(CreateInvInventoryMovementInDto dto);

    InvInventoryMovement toMovementDomain(UpdateInvInventoryMovementInDto dto);

    InvInventoryMovementOutDto toMovementOutDto(InvInventoryMovement entity);

    List<InvInventoryMovementOutDto> toMovementResponseList(List<InvInventoryMovement> entities);
}
