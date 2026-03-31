package com.quanta.ms.inv.application.port.input;

import com.quanta.common.response.ApiResponseOut;
import com.quanta.ms.inv.application.dto.in.mrp.*;
import com.quanta.ms.inv.application.dto.out.AllocationResult;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RequestMapping("/api/v1/inv/mrp/sales")
public interface IInvInventoryMrpSalesApi {

    @PostMapping("/quote/approved/allocate")
    @Operation(tags = {"MRP Sales"}, summary = "Allocate inventory for approved sales quote")
    Mono<ResponseEntity<ApiResponseOut<AllocationResult>>> allocate(
            @RequestBody MrpSalesAllocateInDto dto);

    @PostMapping("/quote/cancelled/release-reservations")
    @Operation(tags = {"MRP Sales"}, summary = "Release reservations for cancelled sales order")
    Mono<ResponseEntity<ApiResponseOut<Void>>> releaseReservations(
            @RequestBody MrpSalesOrderCancelledReleaseInDto dto);

    @PostMapping("/shipment/shipped")
    @Operation(tags = {"MRP Sales"}, summary = "Process shipment shipped")
    Mono<ResponseEntity<ApiResponseOut<Void>>> onShipmentShipped(
            @RequestBody MrpSalesShipmentShippedInDto dto);

    @PostMapping("/delivery/confirmed")
    @Operation(tags = {"MRP Sales"}, summary = "Process delivery confirmed")
    Mono<ResponseEntity<ApiResponseOut<Void>>> onDeliveryConfirmed(
            @RequestBody MrpSalesDeliveryConfirmedInDto dto);

    @PostMapping("/shipment/cancelled")
    @Operation(tags = {"MRP Sales"}, summary = "Process shipment cancelled")
    Mono<ResponseEntity<ApiResponseOut<Void>>> onShipmentCancelled(
            @RequestBody MrpSalesShipmentCancelledInDto dto);

    @PostMapping("/return/received")
    @Operation(tags = {"MRP Sales"}, summary = "Process return from customer")
    Mono<ResponseEntity<ApiResponseOut<Void>>> onReturnReceived(
            @RequestBody MrpSalesReturnFromCustomerReceivedInDto dto);
}
