package com.quanta.ms.inv.application.port.interactor;

import com.quanta.ms.inv.application.dto.in.InventoryLineDto;
import com.quanta.ms.inv.application.dto.in.command.*;
import com.quanta.ms.inv.application.dto.in.putaway.*;
import com.quanta.ms.inv.application.dto.out.AllocationResult;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.List;

public interface IInventoryLedgerTxService {
    Mono<Void> reserve(ReserveCommandInDto dto);
    Mono<Void> unreserve(ReserveCommandInDto dto);
    Mono<BigDecimal> reserveUpTo(ReserveUpToCommandInDto dto);
    Mono<Void> reserveBatch(ReserveBatchCommandInDto dto);
    Mono<Void> increaseInTransitFromPO(PoTransitCommandInDto dto);
    Mono<Void> decreaseInTransitFromPO(PoTransitCommandInDto dto);
    Mono<Void> receivePurchase(ReceivePurchaseCommandInDto dto);
    Mono<Void> issueToProduction(IssueToProductionCommandInDto dto);
    Mono<Void> issueBatchToProduction(IssueBatchToProductionBatchCommandInDto dto);
    Mono<Void> returnFromProduction(ReturnFromProductionCommandInDto dto);
    Mono<Void> scrap(ScrapCommandInDto dto);
    Mono<Void> receiveProduction(ReceiveProductionCommandInDto dto);
    Mono<Void> shipToCustomer(ShipToCustomerCommandInDto dto);
    Mono<Void> confirmDelivery(ConfirmDeliveryCommandInDto dto);
    Mono<Void> cancelShipment(CancelShipmentCommandInDto dto);
    Mono<Void> returnFromCustomer(ReturnFromCustomerCommandInDto dto);
    Mono<Void> transfer(TransferCommandInDto dto);
    Mono<Void> adjust(AdjustCommandInDto dto);
    Mono<Void> adjustInTransit(AdjustInTransitCommandInDto dto);
    Mono<Void> rebuildProductAggregates(RebuildProductAggregatesCommandInDto dto);
    Mono<Void> moveBatch(InvInventoryMoveBatchInDto dto);
    Mono<Void> applyPutawayLine(ApplyPutawayLineInDto dto);
    Mono<Void> applyPutAwayBatch(ApplyPutawayBatchInDto dto);
    Mono<Void> receivePutawayLine(ApplyReceivePutawayInDto dto);
    Mono<Void> registerFromProductionFinish(RegisterPutAwayFromProductionFinishInDto dto);
    Mono<Void> registerFromPurchaseReceipt(RegisterPutAwayFromPurchaseReceiptInDto dto);
    Mono<AllocationResult> allocateByAvailability(List<InventoryLineDto> demands);
}
