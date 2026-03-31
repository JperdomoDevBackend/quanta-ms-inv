package com.quanta.ms.inv.application.impl;

import com.quanta.ms.inv.application.dto.in.putaway.RequestInvPutAwayDocInDto;
import com.quanta.ms.inv.application.dto.out.InvPutAwayDocOutDto;
import com.quanta.ms.inv.application.dto.out.InvPutAwayLineOutDto;
import com.quanta.ms.inv.application.port.interactor.IInvPutAwayDocService;
import com.quanta.ms.inv.application.port.output.IInvPutAwayDocRepository;
import com.quanta.ms.inv.application.port.output.IInvPutAwayLineRepository;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvPutawayDoc;
import com.quanta.ms.inv.infrastructure.persistence.db.entity.InvPutawayLine;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InvPutAwayDocService implements IInvPutAwayDocService {

    private final IInvPutAwayDocRepository putAwayDocRepository;
    private final IInvPutAwayLineRepository putAwayLineRepository;

    @Override
    public Mono<List<InvPutAwayDocOutDto>> findAllByRefTypeAndRefIdInAndRecordStateIn(RequestInvPutAwayDocInDto dto) {
        return putAwayDocRepository
                .findAllByRefTypeAndRefIdInAndRecordStateIn(dto.refTypeEnum(), dto.refIds(), dto.recordStates())
                .flatMap(docs -> Flux.fromIterable(docs)
                        .concatMap(doc -> putAwayLineRepository
                                .findAllByPutawayDocIdAndRecordStateIn(doc.getId(),
                                        dto.recordStates().stream()
                                                .map(s -> s.getValue())
                                                .collect(Collectors.toList()))
                                .map(lines -> toOutDto(doc, lines)))
                        .collectList());
    }

    private InvPutAwayDocOutDto toOutDto(InvPutawayDoc doc, List<InvPutawayLine> lines) {
        List<InvPutAwayLineOutDto> lineOutDtos = lines.stream()
                .map(line -> new InvPutAwayLineOutDto(
                        line.getId(),
                        line.getPutawayDocId(),
                        line.getProductId(),
                        line.getUnit(),
                        line.getQtyTotal(),
                        line.getQtyPutaway(),
                        line.getQtyReceived(),
                        line.getDefaultWarehouseId(),
                        line.getDefaultLocationId(),
                        line.getMakeToOrder()))
                .toList();

        return new InvPutAwayDocOutDto(
                doc.getId(),
                doc.getRefType(),
                doc.getRefId(),
                doc.getRefCode(),
                doc.getNotes(),
                doc.getStatus(),
                doc.getStagingWarehouseId(),
                doc.getStagingLocationId(),
                lineOutDtos);
    }
}
