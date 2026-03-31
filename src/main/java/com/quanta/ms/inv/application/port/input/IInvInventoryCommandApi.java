package com.quanta.ms.inv.application.port.input;

import com.quanta.common.response.ApiResponseOut;
import com.quanta.ms.inv.application.dto.in.command.*;
import com.quanta.ms.inv.application.dto.in.putaway.*;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@RequestMapping("/api/v1/inv/commands")
public interface IInvInventoryCommandApi {

    @PostMapping("/reserve")
    @Operation(tags = {"Inventory Commands"}, summary = "Reserve inventory")
    Mono<ResponseEntity<ApiResponseOut<Void>>> reserve(@RequestBody ReserveCommandInDto dto);

    @PostMapping("/unreserve")
    @Operation(tags = {"Inventory Commands"}, summary = "Unreserve inventory")
    Mono<ResponseEntity<ApiResponseOut<Void>>> unreserve(@RequestBody ReserveCommandInDto dto);

    @PostMapping("/reserve/batch")
    @Operation(tags = {"Inventory Commands"}, summary = "Reserve inventory batch")
    Mono<ResponseEntity<ApiResponseOut<Void>>> reserveBatch(@RequestBody ReserveBatchCommandInDto dto);

    @PostMapping("/reserve-up-to")
    @Operation(tags = {"Inventory Commands"}, summary = "Reserve up to qty")
    Mono<ResponseEntity<ApiResponseOut<BigDecimal>>> reserveUpTo(@RequestBody ReserveUpToCommandInDto dto);

    @PostMapping("/po/in-transit/increase")
    @Operation(tags = {"Inventory Commands"}, summary = "Increase PO in-transit")
    Mono<ResponseEntity<ApiResponseOut<Void>>> increaseInTransitFromPO(@RequestBody PoTransitCommandInDto dto);

    @PostMapping("/po/in-transit/decrease")
    @Operation(tags = {"Inventory Commands"}, summary = "Decrease PO in-transit")
    Mono<ResponseEntity<ApiResponseOut<Void>>> decreaseInTransitFromPO(@RequestBody PoTransitCommandInDto dto);

    @PostMapping("/po/receipt")
    @Operation(tags = {"Inventory Commands"}, summary = "Receive purchase order")
    Mono<ResponseEntity<ApiResponseOut<Void>>> receivePurchase(@RequestBody ReceivePurchaseCommandInDto dto);

    @PostMapping("/prod/issue")
    @Operation(tags = {"Inventory Commands"}, summary = "Issue to production")
    Mono<ResponseEntity<ApiResponseOut<Void>>> issueToProduction(@RequestBody IssueToProductionCommandInDto dto);

    @PostMapping("/prod/issue/batch")
    @Operation(tags = {"Inventory Commands"}, summary = "Issue batch to production")
    Mono<ResponseEntity<ApiResponseOut<Void>>> issueBatchToProduction(@RequestBody IssueBatchToProductionBatchCommandInDto dto);

    @PostMapping("/prod/return")
    @Operation(tags = {"Inventory Commands"}, summary = "Return from production")
    Mono<ResponseEntity<ApiResponseOut<Void>>> returnFromProduction(@RequestBody ReturnFromProductionCommandInDto dto);

    @PostMapping("/prod/scrap")
    @Operation(tags = {"Inventory Commands"}, summary = "Scrap inventory")
    Mono<ResponseEntity<ApiResponseOut<Void>>> scrap(@RequestBody ScrapCommandInDto dto);

    @PostMapping("/prod/receipt")
    @Operation(tags = {"Inventory Commands"}, summary = "Receive production output")
    Mono<ResponseEntity<ApiResponseOut<Void>>> receiveProduction(@RequestBody ReceiveProductionCommandInDto dto);

    @PostMapping("/sales/ship")
    @Operation(tags = {"Inventory Commands"}, summary = "Ship to customer")
    Mono<ResponseEntity<ApiResponseOut<Void>>> shipToCustomer(@RequestBody ShipToCustomerCommandInDto dto);

    @PostMapping("/sales/deliver")
    @Operation(tags = {"Inventory Commands"}, summary = "Confirm delivery")
    Mono<ResponseEntity<ApiResponseOut<Void>>> confirmDelivery(@RequestBody ConfirmDeliveryCommandInDto dto);

    @PostMapping("/sales/cancel-shipment")
    @Operation(tags = {"Inventory Commands"}, summary = "Cancel shipment")
    Mono<ResponseEntity<ApiResponseOut<Void>>> cancelShipment(@RequestBody CancelShipmentCommandInDto dto);

    @PostMapping("/sales/return")
    @Operation(tags = {"Inventory Commands"}, summary = "Return from customer")
    Mono<ResponseEntity<ApiResponseOut<Void>>> returnFromCustomer(@RequestBody ReturnFromCustomerCommandInDto dto);

    @PostMapping("/transfer")
    @Operation(tags = {"Inventory Commands"}, summary = "Transfer inventory")
    Mono<ResponseEntity<ApiResponseOut<Void>>> transfer(@RequestBody TransferCommandInDto dto);

    @PostMapping("/adjust")
    @Operation(tags = {"Inventory Commands"}, summary = "Adjust inventory")
    Mono<ResponseEntity<ApiResponseOut<Void>>> adjust(@RequestBody AdjustCommandInDto dto);

    @PostMapping("/adjustInTransit")
    @Operation(tags = {"Inventory Commands"}, summary = "Adjust in-transit inventory")
    Mono<ResponseEntity<ApiResponseOut<Void>>> adjustInTransit(@RequestBody AdjustInTransitCommandInDto dto);

    @PostMapping("/rebuild-product-aggregates")
    @Operation(tags = {"Inventory Commands"}, summary = "Rebuild product aggregates")
    Mono<ResponseEntity<ApiResponseOut<Void>>> rebuildProductAggregates(@RequestBody RebuildProductAggregatesCommandInDto dto);

    @PostMapping("/apply")
    @Operation(tags = {"Inventory Commands"}, summary = "Apply putaway line")
    Mono<ResponseEntity<ApiResponseOut<Void>>> applyPutaway(@RequestBody ApplyPutawayLineInDto dto);

    @PostMapping("/apply-batch")
    @Operation(tags = {"Inventory Commands"}, summary = "Apply putaway batch")
    Mono<ResponseEntity<ApiResponseOut<Void>>> applyPutawayBatch(@RequestBody ApplyPutawayBatchInDto dto);

    @PostMapping("/putaway/receive-line")
    @Operation(tags = {"Inventory Commands"}, summary = "Receive putaway line")
    Mono<ResponseEntity<ApiResponseOut<Void>>> receivePutawayLine(@RequestBody ApplyReceivePutawayInDto dto);

    @PostMapping("/register/production-finish")
    @Operation(tags = {"Inventory Commands"}, summary = "Register production finish putaway")
    Mono<ResponseEntity<ApiResponseOut<Void>>> registerFromProductionFinish(@RequestBody RegisterPutAwayFromProductionFinishInDto dto);

    @PostMapping("/register/purchase-receipt")
    @Operation(tags = {"Inventory Commands"}, summary = "Register purchase receipt putaway")
    Mono<ResponseEntity<ApiResponseOut<Void>>> registerFromPurchaseReceipt(@RequestBody RegisterPutAwayFromPurchaseReceiptInDto dto);
}
