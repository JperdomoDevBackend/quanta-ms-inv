package com.quanta.ms.inv.domain.mappers;

import com.quanta.ms.inv.application.dto.in.create.CreateInvLocationInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvLocationInDto;
import com.quanta.ms.inv.application.dto.out.InvLocationOutDto;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvLocation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IInvLocationMapper {

    @Mapping(target = "id", ignore = true)
    InvLocation toDomain(CreateInvLocationInDto dto);

    InvLocation toDomain(UpdateInvLocationInDto dto);

    InvLocationOutDto toOutDto(InvLocation entity);

    List<InvLocationOutDto> toResponseList(List<InvLocation> entities);
}
