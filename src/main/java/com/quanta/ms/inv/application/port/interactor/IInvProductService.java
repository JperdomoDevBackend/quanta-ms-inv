package com.quanta.ms.inv.application.port.interactor;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.domain.reference.enums.common.CommonRecordStateEnum;
import com.quanta.domain.reference.enums.inv.InvTypeProductEnum;
import com.quanta.ms.inv.application.dto.in.create.CreateInvProductInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvProductInDto;
import com.quanta.ms.inv.application.dto.out.InvProductGridRowOutDto;
import com.quanta.ms.inv.application.dto.out.InvProductQtyOutDto;
import com.quanta.ms.inv.application.dto.out.InvProductSearchMinimalOutDto;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvProduct;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IInvProductService {
    Mono<InvProduct> save(CreateInvProductInDto dto);
    Mono<InvProduct> update(UpdateInvProductInDto dto);
    Mono<Void> deleteById(Integer id);
    Mono<List<InvProduct>> findAllByRecordStateIn(List<String> recordStates);
    Mono<InvProduct> findByIdAndRecordStateIn(Integer id, List<String> recordStates);
    Mono<Void> updateRecordState(Integer id, RecordStateEnum recordStateEnum);
    Mono<List<InvProductSearchMinimalOutDto>> searchActiveProductsByTextAndLimit(String searchTerm, int limit, String type);
    Mono<List<InvProductGridRowOutDto>> findActiveRowsForGrid();
    Mono<List<InvProductSearchMinimalOutDto>> findAllByIdIn(List<Integer> productIds);
    Mono<List<InvProductSearchMinimalOutDto>> findAllByIdInAndTypeAndRecordStateIn(List<Integer> ids, InvTypeProductEnum type, List<CommonRecordStateEnum> recordStates);
    Mono<List<InvProductQtyOutDto>> findQtyGridRowsByTypeAndRecordStateIn(InvTypeProductEnum type, List<CommonRecordStateEnum> recordStates);
}
