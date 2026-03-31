package com.quanta.ms.inv.domain.mappers;

import com.quanta.ms.inv.application.dto.in.mrpreservation.MrpReservationLineInDto;
import com.quanta.ms.inv.application.dto.out.MrpReservationLineOutDto;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvMrpReservationLine;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IInvMrpReservationLineMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "refType", ignore = true)
    @Mapping(target = "refId", ignore = true)
    @Mapping(source = "quantity", target = "qtyReserved")
    InvMrpReservationLine toDomain(MrpReservationLineInDto dto);

    @Mapping(target = "qtyOpen", expression = "java(entity.getQtyReserved().subtract(entity.getQtyConsumed()).subtract(entity.getQtyReleased()))")
    MrpReservationLineOutDto toResponse(InvMrpReservationLine entity);

    List<MrpReservationLineOutDto> toResponseList(List<InvMrpReservationLine> entities);
}
