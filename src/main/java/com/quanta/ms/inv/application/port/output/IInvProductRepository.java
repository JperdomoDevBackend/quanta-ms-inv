package com.quanta.ms.inv.application.port.output;

import com.quanta.domain.reference.enums.common.CommonRecordStateEnum;
import com.quanta.domain.reference.enums.inv.InvTypeProductEnum;
import com.quanta.ms.inv.application.dto.out.InvProductGridRowOutDto;
import com.quanta.ms.inv.application.dto.out.InvProductQtyOutDto;
import com.quanta.ms.inv.application.dto.out.InvProductSearchMinimalOutDto;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvProduct;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IInvProductRepository {
    Mono<InvProduct> findById(Integer id);
    Mono<List<InvProduct>> findAllByRecordStateIn(List<String> recordStates);
    Mono<InvProduct> findByIdAndRecordStateIn(Integer id, List<String> recordStates);
    Mono<InvProduct> save(InvProduct entity);
    Mono<InvProduct> update(InvProduct entity);
    Mono<Void> deleteById(Integer id);
    Mono<InvProduct> findActiveForUpdate(Integer productId);
    Mono<List<InvProductSearchMinimalOutDto>> searchActiveProductsByTextAndLimit(String searchTerm, int limit, String type);
    Mono<List<InvProductGridRowOutDto>> findActiveRowsForGrid();
    Mono<List<InvProductSearchMinimalOutDto>> findAllByIdIn(List<Integer> productIds);
    Mono<List<InvProductSearchMinimalOutDto>> findAllByIdInAndTypeAndRecordStateIn(List<Integer> ids, InvTypeProductEnum type, List<CommonRecordStateEnum> recordStates);
    Mono<List<InvProductQtyOutDto>> findQtyGridRowsByTypeAndRecordStateIn(InvTypeProductEnum type, List<CommonRecordStateEnum> recordStates);
}
