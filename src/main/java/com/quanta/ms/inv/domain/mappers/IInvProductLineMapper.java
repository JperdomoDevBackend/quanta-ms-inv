package com.quanta.ms.inv.domain.mappers;

import com.quanta.ms.inv.application.dto.in.create.CreateInvProductLineInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvProductLineInDto;
import com.quanta.ms.inv.application.dto.out.InvProductLineOutDto;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvProductLine;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IInvProductLineMapper {

    @Mapping(target = "id", ignore = true)
    InvProductLine toDomain(CreateInvProductLineInDto dto);

    InvProductLine toDomain(UpdateInvProductLineInDto dto);

    InvProductLineOutDto toOutDto(InvProductLine entity);

    List<InvProductLineOutDto> toResponseList(List<InvProductLine> entities);
}
