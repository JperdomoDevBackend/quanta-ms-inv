package com.quanta.ms.inv.application.port.interactor;

import com.quanta.common.util.enums.RecordStateEnum;
import com.quanta.ms.inv.application.dto.in.create.CreateInvProductLineInDto;
import com.quanta.ms.inv.application.dto.in.update.UpdateInvProductLineInDto;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvProductLine;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IInvProductLineService {
    Mono<InvProductLine> save(CreateInvProductLineInDto dto);
    Mono<InvProductLine> update(UpdateInvProductLineInDto dto);
    Mono<Void> deleteById(Integer id);
    Mono<List<InvProductLine>> findAllByRecordStateIn(List<String> recordStates);
    Mono<InvProductLine> findByIdAndRecordStateIn(Integer id, List<String> recordStates);
    Mono<Void> updateRecordState(Integer id, RecordStateEnum recordStateEnum);
}
