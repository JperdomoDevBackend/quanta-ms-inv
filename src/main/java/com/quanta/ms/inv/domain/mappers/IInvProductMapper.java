package com.quanta.ms.inv.domain.mappers;

import com.quanta.domain.reference.enums.inv.InvEnumMappers;
import com.quanta.domain.reference.enums.prd.PrdEnumMappers;
import com.quanta.ms.inv.application.dto.in.create.CreateInvProductInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvProductInDto;
import com.quanta.ms.inv.application.dto.out.InvProductOutDto;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvProduct;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

import static org.mapstruct.NullValuePropertyMappingStrategy.IGNORE;

@Mapper(
        componentModel = "spring",
        uses = {InvEnumMappers.class, PrdEnumMappers.class},
        nullValuePropertyMappingStrategy = IGNORE
)
public interface IInvProductMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "type", source = "typeProductEnum", qualifiedByName = "typeProductEnumToString")
    @Mapping(target = "currency", source = "currencyEnum", qualifiedByName = "currencyEnumToString")
    @Mapping(target = "valuationMethod", source = "valuationMethodEnum", qualifiedByName = "valuationMethodEnumToString")
    @Mapping(target = "productionModel", source = "productionModelEnum", qualifiedByName = "productionModelEnumToString")
    InvProduct toDomain(CreateInvProductInDto dto);

    @Mapping(target = "type", source = "typeProductEnum", qualifiedByName = "typeProductEnumToString")
    @Mapping(target = "currency", source = "currencyEnum", qualifiedByName = "currencyEnumToString")
    @Mapping(target = "valuationMethod", source = "valuationMethodEnum", qualifiedByName = "valuationMethodEnumToString")
    @Mapping(target = "productionModel", source = "productionModelEnum", qualifiedByName = "productionModelEnumToString")
    InvProduct toDomain(UpdateInvProductInDto dto);

    @Mapping(target = "typeProductEnum", source = "type", qualifiedByName = "stringToTypeProductEnum")
    @Mapping(target = "currencyEnum", source = "currency", qualifiedByName = "stringToCurrencyEnum")
    @Mapping(target = "valuationMethodEnum", source = "valuationMethod", qualifiedByName = "stringToValuationMethodEnum")
    @Mapping(target = "productionModelEnum", source = "productionModel", qualifiedByName = "stringToProductionModelEnum")
    InvProductOutDto toOutDto(InvProduct entity);

    @Mapping(target = "typeProductEnum", source = "type", qualifiedByName = "stringToTypeProductEnum")
    @Mapping(target = "currencyEnum", source = "currency", qualifiedByName = "stringToCurrencyEnum")
    @Mapping(target = "valuationMethodEnum", source = "valuationMethod", qualifiedByName = "stringToValuationMethodEnum")
    @Mapping(target = "productionModelEnum", source = "productionModel", qualifiedByName = "stringToProductionModelEnum")
    List<InvProductOutDto> toResponseList(List<InvProduct> entities);
}
