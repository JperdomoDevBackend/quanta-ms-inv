package com.quanta.ms.inv.application.port.interactor;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.ms.inv.application.dto.in.create.CreateInvProductBomInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvProductBomInDto;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvProductBom;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IInvProductBomService {
    Mono<InvProductBom> save(CreateInvProductBomInDto dto);
    Mono<InvProductBom> update(UpdateInvProductBomInDto dto);
    Mono<Void> deleteById(Integer id);
    Mono<List<InvProductBom>> findAllByRecordStateIn(List<String> recordStates);
    Mono<InvProductBom> findByIdAndRecordStateIn(Integer id, List<String> recordStates);
    Mono<Void> updateRecordState(Integer id, RecordStateEnum recordStateEnum);
}
