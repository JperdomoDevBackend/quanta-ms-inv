package com.quanta.ms.inv.application.port.input;

import com.quanta.common.response.ApiResponseOut;
import com.quanta.ms.inv.application.dto.in.mrp.*;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RequestMapping("/api/v1/inv/mrp/pur")
public interface IInvInventoryMrpPurApi {

    @PostMapping("/purchase-orders/sent")
    @Operation(tags = {"MRP Purchase"}, summary = "Process purchase order sent (in-transit)")
    Mono<ResponseEntity<ApiResponseOut<Void>>> onPurchaseOrderSent(
            @RequestBody MrpPoSentInDto dto);

    @PostMapping("/purchase-orders/rejected-or-cancelled")
    @Operation(tags = {"MRP Purchase"}, summary = "Process purchase order rejected or cancelled")
    Mono<ResponseEntity<ApiResponseOut<Void>>> onPurchaseOrderRejectedOrCancelled(
            @RequestBody MrpPoRejectedOrCancelledInDto dto);

    @PostMapping("/purchase-orders/receipt")
    @Operation(tags = {"MRP Purchase"}, summary = "Process purchase order receipt")
    Mono<ResponseEntity<ApiResponseOut<Void>>> onPurchaseOrderReceipt(
            @RequestBody MrpPoReceiptInDto dto);
}
