package com.rupeek.maidbooking_interview.domain.payment;

import java.util.Map;

public class UpiPaymentHandler implements PaymentMethodHandler {
    private static final String VPA_PATTERN = "^[\\w.\\-]{2,}@[a-zA-Z]{2,}$";

    @Override
    public PaymentMethodType supports() {
        return PaymentMethodType.UPI;
    }

    @Override
    public void validate(Map<String, String> details) {
        String vpa = details == null ? null : details.get("vpa");
        if (vpa == null || !vpa.matches(VPA_PATTERN)) {
            throw new IllegalArgumentException("A valid UPI id (vpa) is required");
        }
    }
}
