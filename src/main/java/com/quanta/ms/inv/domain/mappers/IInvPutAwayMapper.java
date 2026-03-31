package com.quanta.ms.inv.domain.mappers;

import com.quanta.ms.inv.application.dto.out.InvPutAwayDocOutDto;
import com.quanta.ms.inv.application.dto.out.InvPutAwayLineOutDto;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvPutawayDoc;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvPutawayLine;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IInvPutAwayMapper {

    InvPutAwayDocOutDto toDocOutDto(InvPutawayDoc entity);

    List<InvPutAwayDocOutDto> toDocResponseList(List<InvPutawayDoc> entities);

    InvPutAwayLineOutDto toLineOutDto(InvPutawayLine entity);

    List<InvPutAwayLineOutDto> toLineResponseList(List<InvPutawayLine> entities);
}
