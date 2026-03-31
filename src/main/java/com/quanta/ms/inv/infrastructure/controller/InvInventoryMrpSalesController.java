package com.quanta.ms.inv.infrastructure.controller;

import com.quanta.common.response.ApiResponseFactory;
import com.quanta.common.response.ApiResponseOut;
import com.quanta.ms.inv.application.dto.in.mrp.*;
import com.quanta.ms.inv.application.dto.out.AllocationResult;
import com.quanta.ms.inv.application.port.input.IInvInventoryMrpSalesApi;
import com.quanta.ms.inv.application.port.interactor.IInventoryMrpSalesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/inv/mrp/sales")
@RequiredArgsConstructor
public class InvInventoryMrpSalesController implements IInvInventoryMrpSalesApi {

    private final IInventoryMrpSalesService service;

    @Override
    public Mono<ResponseEntity<ApiResponseOut<AllocationResult>>> allocate(MrpSalesAllocateInDto dto) {
        return service.onSalesQuoteApprovedAllocate(dto)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> releaseReservations(MrpSalesOrderCancelledReleaseInDto dto) {
        return service.onSalesOrderCancelledReleaseReservations(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> onShipmentShipped(MrpSalesShipmentShippedInDto dto) {
        return service.onSalesShipmentShipped(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> onDeliveryConfirmed(MrpSalesDeliveryConfirmedInDto dto) {
        return service.onSalesDeliveryConfirmed(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> onShipmentCancelled(MrpSalesShipmentCancelledInDto dto) {
        return service.onSalesShipmentCancelled(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> onReturnReceived(MrpSalesReturnFromCustomerReceivedInDto dto) {
        return service.onSalesReturnFromCustomerReceived(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }
}
