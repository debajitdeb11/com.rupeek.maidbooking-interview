package com.rupeek.maidbooking_interview.domain.payment;

import com.rupeek.maidbooking_interview.domain.common.Money;

public interface PaymentGateway {
    GatewayResponse charge(GatewayChargeRequest request);
    GatewayResponse refund(String gatewayRef, Money money);
}
