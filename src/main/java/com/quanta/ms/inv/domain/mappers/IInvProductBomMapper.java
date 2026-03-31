package com.quanta.ms.inv.domain.mappers;

import com.quanta.ms.inv.application.dto.in.create.CreateInvProductBomInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvProductBomInDto;
import com.quanta.ms.inv.application.dto.out.InvProductBomOutDto;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvProductBom;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IInvProductBomMapper {

    @Mapping(target = "id", ignore = true)
    InvProductBom toDomain(CreateInvProductBomInDto dto);

    InvProductBom toDomain(UpdateInvProductBomInDto dto);

    InvProductBomOutDto toOutDto(InvProductBom entity);

    List<InvProductBomOutDto> toResponseList(List<InvProductBom> entities);
}
