package com.quanta.ms.inv.domain.mappers;

import com.quanta.ms.inv.application.dto.in.create.CreateInvUserInventoryRulesInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvUserInventoryRulesInDto;
import com.quanta.ms.inv.application.dto.out.InvUserInventoryRulesOutDto;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvUserInventoryRules;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IInvUserInventoryRulesMapper {

    @Mapping(target = "id", ignore = true)
    InvUserInventoryRules toDomain(CreateInvUserInventoryRulesInDto dto);

    InvUserInventoryRules toDomain(UpdateInvUserInventoryRulesInDto dto);

    InvUserInventoryRulesOutDto toOutDto(InvUserInventoryRules entity);

    List<InvUserInventoryRulesOutDto> toResponseList(List<InvUserInventoryRules> entities);
}
