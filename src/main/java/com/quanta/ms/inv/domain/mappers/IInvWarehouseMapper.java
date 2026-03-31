package com.quanta.ms.inv.domain.mappers;

import com.quanta.ms.inv.application.dto.in.create.CreateInvWarehouseInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvWarehouseInDto;
import com.quanta.ms.inv.application.dto.out.InvWarehouseOutDto;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvWarehouse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IInvWarehouseMapper {

    @Mapping(target = "id", ignore = true)
    InvWarehouse toDomain(CreateInvWarehouseInDto dto);

    InvWarehouse toDomain(UpdateInvWarehouseInDto dto);

    InvWarehouseOutDto toOutDto(InvWarehouse entity);

    List<InvWarehouseOutDto> toResponseList(List<InvWarehouse> entities);
}
