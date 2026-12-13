package com.rupeek.maidbooking_interview.domain.payment;

import com.rupeek.maidbooking_interview.domain.common.InvalidStateTransitionException;
import com.rupeek.maidbooking_interview.domain.common.Money;
import lombok.Getter;

import java.util.UUID;

public class Payment {
    @Getter
    private final String id;
    @Getter
    private final String occurrenceId;
    @Getter
    private final Money amount;
    @Getter
    private final PaymentMethodType method;
    @Getter
    private PaymentStatus status;
    @Getter
    private final String idempotencyKey;
    @Getter
    private String gatewayReference;
    @Getter
    private Money refundedAmount;

    public Payment(String occurrenceId, Money amount, PaymentMethodType method, String idempotencyKey) {
        this.id = UUID.randomUUID().toString();
        this.occurrenceId = occurrenceId;
        this.amount = amount;
        this.method = method;
        this.idempotencyKey = idempotencyKey;
        this.status = PaymentStatus.PENDING;
        this.refundedAmount = Money.zero(amount.getCurrency());
    }

    public void markSuccess(String gatewayRef) {
        assertStatus(PaymentStatus.SUCCESS, PaymentStatus.PENDING);
        this.gatewayReference = gatewayRef;
        this.status = PaymentStatus.SUCCESS;
    }

    public void markFailed() {
        assertStatus(PaymentStatus.FAILED, PaymentStatus.PENDING);
        this.status = PaymentStatus.FAILED;
    }

    public void refund(Money refund) {
        assertStatus(PaymentStatus.REFUNDED, PaymentStatus.SUCCESS, PaymentStatus.PARTIALLY_REFUNDED);
        Money totalRefunded = refundedAmount.add(refund);
        if (!amount.isGreaterThanOrEqualTo(totalRefunded)) {
            throw new IllegalArgumentException("Refund exceeds the paid amount");
        }
        this.refundedAmount = totalRefunded;
        this.status = totalRefunded.isGreaterThanOrEqualTo(amount) ? PaymentStatus.REFUNDED : PaymentStatus.PARTIALLY_REFUNDED;
    }

    private void assertStatus(PaymentStatus target, PaymentStatus... allowedFrom) {
        for (PaymentStatus allowed : allowedFrom) {
            if (status == allowed) {
                return;
            }
        }
        throw new InvalidStateTransitionException("Payment", status, target);
    }

}
