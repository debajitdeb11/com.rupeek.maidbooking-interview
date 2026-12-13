package com.rupeek.maidbooking_interview.domain.payment;

import java.util.Map;

public class WalletPaymentHandler implements PaymentMethodHandler {
    @Override
    public PaymentMethodType supports() {
        return PaymentMethodType.WALLET;
    }

    @Override
    public void validate(Map<String, String> details) {
        String walletId = details == null ? null : details.get("walletId");
        if (walletId == null || walletId.isBlank()) {
            throw new IllegalArgumentException("A walletId is required");
        }
    }
}
