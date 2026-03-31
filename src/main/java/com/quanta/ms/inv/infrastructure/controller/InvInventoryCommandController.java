package com.quanta.ms.inv.infrastructure.controller;

import com.quanta.common.response.ApiResponseFactory;
import com.quanta.common.response.ApiResponseOut;
import com.quanta.ms.inv.application.dto.in.command.*;
import com.quanta.ms.inv.application.dto.in.putaway.*;
import com.quanta.ms.inv.application.port.input.IInvInventoryCommandApi;
import com.quanta.ms.inv.application.port.interactor.IInventoryLedgerTxService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/inv/commands")
@RequiredArgsConstructor
public class InvInventoryCommandController implements IInvInventoryCommandApi {

    private final IInventoryLedgerTxService ledgerTxService;

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> reserve(ReserveCommandInDto dto) {
        return ledgerTxService.reserve(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> unreserve(ReserveCommandInDto dto) {
        return ledgerTxService.unreserve(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> reserveBatch(ReserveBatchCommandInDto dto) {
        return ledgerTxService.reserveBatch(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<BigDecimal>>> reserveUpTo(ReserveUpToCommandInDto dto) {
        return ledgerTxService.reserveUpTo(dto)
                .map(ApiResponseFactory::ok)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> increaseInTransitFromPO(PoTransitCommandInDto dto) {
        return ledgerTxService.increaseInTransitFromPO(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> decreaseInTransitFromPO(PoTransitCommandInDto dto) {
        return ledgerTxService.decreaseInTransitFromPO(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> receivePurchase(ReceivePurchaseCommandInDto dto) {
        return ledgerTxService.receivePurchase(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> issueToProduction(IssueToProductionCommandInDto dto) {
        return ledgerTxService.issueToProduction(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> issueBatchToProduction(IssueBatchToProductionBatchCommandInDto dto) {
        return ledgerTxService.issueBatchToProduction(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> returnFromProduction(ReturnFromProductionCommandInDto dto) {
        return ledgerTxService.returnFromProduction(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> scrap(ScrapCommandInDto dto) {
        return ledgerTxService.scrap(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> receiveProduction(ReceiveProductionCommandInDto dto) {
        return ledgerTxService.receiveProduction(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> shipToCustomer(ShipToCustomerCommandInDto dto) {
        return ledgerTxService.shipToCustomer(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> confirmDelivery(ConfirmDeliveryCommandInDto dto) {
        return ledgerTxService.confirmDelivery(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> cancelShipment(CancelShipmentCommandInDto dto) {
        return ledgerTxService.cancelShipment(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> returnFromCustomer(ReturnFromCustomerCommandInDto dto) {
        return ledgerTxService.returnFromCustomer(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> transfer(TransferCommandInDto dto) {
        return ledgerTxService.transfer(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> adjust(AdjustCommandInDto dto) {
        return ledgerTxService.adjust(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> adjustInTransit(AdjustInTransitCommandInDto dto) {
        return ledgerTxService.adjustInTransit(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> rebuildProductAggregates(RebuildProductAggregatesCommandInDto dto) {
        return ledgerTxService.rebuildProductAggregates(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> applyPutaway(ApplyPutawayLineInDto dto) {
        return ledgerTxService.applyPutawayLine(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> applyPutawayBatch(ApplyPutawayBatchInDto dto) {
        return ledgerTxService.applyPutAwayBatch(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> receivePutawayLine(ApplyReceivePutawayInDto dto) {
        return ledgerTxService.receivePutawayLine(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> registerFromProductionFinish(RegisterPutAwayFromProductionFinishInDto dto) {
        return ledgerTxService.registerFromProductionFinish(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }

    @Override
    public Mono<ResponseEntity<ApiResponseOut<Void>>> registerFromPurchaseReceipt(RegisterPutAwayFromPurchaseReceiptInDto dto) {
        return ledgerTxService.registerFromPurchaseReceipt(dto)
                .thenReturn(ResponseEntity.noContent().<ApiResponseOut<Void>>build());
    }
}
