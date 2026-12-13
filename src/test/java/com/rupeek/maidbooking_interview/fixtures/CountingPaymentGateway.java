package com.rupeek.maidbooking_interview.fixtures;

import com.rupeek.maidbooking_interview.domain.common.Money;
import com.rupeek.maidbooking_interview.domain.payment.GatewayChargeRequest;
import com.rupeek.maidbooking_interview.domain.payment.GatewayResponse;
import com.rupeek.maidbooking_interview.domain.payment.PaymentGateway;
import com.rupeek.maidbooking_interview.infrastructure.gateway.MockPaymentGateway;

import java.util.concurrent.atomic.AtomicInteger;

public class CountingPaymentGateway implements PaymentGateway {
    private final PaymentGateway delegate = new MockPaymentGateway();
    private final AtomicInteger chargeCalls = new AtomicInteger();
    private final AtomicInteger refundCalls = new AtomicInteger();

    @Override
    public GatewayResponse charge(GatewayChargeRequest request) {
        chargeCalls.incrementAndGet();
        return delegate.charge(request);
    }

    @Override
    public GatewayResponse refund(String gatewayRef, Money money) {
        refundCalls.incrementAndGet();
        return delegate.refund(gatewayRef, money);
    }

    public int getChargeCalls() {
        return chargeCalls.get();
    }

    public int getRefundCalls() {
        return refundCalls.get();
    }
}
