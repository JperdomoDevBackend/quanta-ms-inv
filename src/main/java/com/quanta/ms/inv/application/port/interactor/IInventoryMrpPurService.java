package com.quanta.ms.inv.application.port.interactor;

import com.quanta.ms.inv.application.dto.in.mrp.*;
import reactor.core.publisher.Mono;

public interface IInventoryMrpPurService {
    Mono<Void> onPurchaseOrderSent(MrpPoSentInDto dto);
    Mono<Void> onPurchaseOrderRejectedOrCancelled(MrpPoRejectedOrCancelledInDto dto);
    Mono<Void> onPurchaseOrderReceipt(MrpPoReceiptInDto dto);
}
