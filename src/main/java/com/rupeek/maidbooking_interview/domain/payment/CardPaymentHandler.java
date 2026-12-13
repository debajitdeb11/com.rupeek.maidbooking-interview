package com.rupeek.maidbooking_interview.domain.payment;

import java.util.Map;

public class CardPaymentHandler implements PaymentMethodHandler {
    @Override
    public PaymentMethodType supports() {
        return PaymentMethodType.CARD;
    }

    @Override
    public void validate(Map<String, String> details) {
        String cardNumber = details == null ? null : details.get("cardNumber");
        String cvv = details == null ? null : details.get("cvv");
        if (cardNumber == null || !cardNumber.matches("\\d{13,19}")) {
            throw new IllegalArgumentException("A valid cardNumber (13-19 digits) is required");
        }
        if (cvv == null || !cvv.matches("\\d{3,4}")) {
            throw new IllegalArgumentException("A valid cvv (3-4 digits) is required");
        }
    }
}
