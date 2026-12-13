package com.rupeek.maidbooking_interview.domain.payment;

import com.rupeek.maidbooking_interview.domain.common.Money;

import java.util.Map;

public interface PaymentMethodHandler {
    PaymentMethodType supports();

    // Throws IllegalArgumentException when the method specific details are invalid
    void validate(Map<String, String> details);

    default GatewayChargeRequest toChargeRequest(Money money, Map<String, String> details) {
        return new GatewayChargeRequest(money, supports(), details);
    }
}
