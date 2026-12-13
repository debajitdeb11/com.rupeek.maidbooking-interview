package com.rupeek.maidbooking_interview.infrastructure.gateway;

import com.rupeek.maidbooking_interview.domain.common.Money;
import com.rupeek.maidbooking_interview.domain.payment.GatewayChargeRequest;
import com.rupeek.maidbooking_interview.domain.payment.GatewayResponse;
import com.rupeek.maidbooking_interview.domain.payment.PaymentGateway;
import org.springframework.stereotype.Component;

import java.util.UUID;

// Fake third party gateway. A card number ending in 0000 is declined to simulate failures.
@Component
public class MockPaymentGateway implements PaymentGateway {
    @Override
    public GatewayResponse charge(GatewayChargeRequest request) {
        String cardNumber = request.getDetails().get("cardNumber");
        if (cardNumber != null && cardNumber.endsWith("0000")) {
            return GatewayResponse.failure("Card declined by mock gateway");
        }
        return GatewayResponse.success("MOCK-" + UUID.randomUUID());
    }

    @Override
    public GatewayResponse refund(String gatewayRef, Money money) {
        return GatewayResponse.success("MOCK-REFUND-" + UUID.randomUUID());
    }
}
