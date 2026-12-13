package com.rupeek.maidbooking_interview.domain.common;

public class PaymentFailedException extends DomainException {
    public PaymentFailedException(String reason) {
        super("Payment failed: " + reason);
    }
}
