package com.quanta.ms.inv.infrastructure.controller;

import com.quanta.common.response.ApiResponseOut;
import com.quanta.ms.inv.application.dto.in.mrp.*;
import com.quanta.ms.inv.application.port.input.IInvInventoryMrpPurApi;
import com.quanta.ms.inv.application.port.interactor.IInventoryMrpPurService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/inv/mrp/pur")
@RequiredArgsConstructor
public class InvInventoryMrpPurController implements IInvInventoryMrpPurApi {

    private final IInventoryMrpPurService service;

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> onPurchaseOrderSent(MrpPoSentInDto dto) {
        return service.onPurchaseOrderSent(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> onPurchaseOrderRejectedOrCancelled(
            MrpPoRejectedOrCancelledInDto dto) {
        return service.onPurchaseOrderRejectedOrCancelled(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> onPurchaseOrderReceipt(MrpPoReceiptInDto dto) {
        return service.onPurchaseOrderReceipt(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }
}
