package com.quanta.ms.inv.application.port.interactor;

import com.quanta.ms.inv.application.dto.in.mrp.*;
import com.quanta.ms.inv.application.dto.out.AllocationResult;
import reactor.core.publisher.Mono;

public interface IInventoryMrpSalesService {
    Mono<AllocationResult> onSalesQuoteApprovedAllocate(MrpSalesAllocateInDto dto);
    Mono<Void> onSalesOrderCancelledReleaseReservations(MrpSalesOrderCancelledReleaseInDto dto);
    Mono<Void> onSalesShipmentShipped(MrpSalesShipmentShippedInDto dto);
    Mono<Void> onSalesDeliveryConfirmed(MrpSalesDeliveryConfirmedInDto dto);
    Mono<Void> onSalesShipmentCancelled(MrpSalesShipmentCancelledInDto dto);
    Mono<Void> onSalesReturnFromCustomerReceived(MrpSalesReturnFromCustomerReceivedInDto dto);
}
