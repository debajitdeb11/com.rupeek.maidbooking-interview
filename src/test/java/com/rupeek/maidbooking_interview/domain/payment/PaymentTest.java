package com.rupeek.maidbooking_interview.domain.payment;

import com.rupeek.maidbooking_interview.domain.common.InvalidStateTransitionException;
import com.rupeek.maidbooking_interview.domain.common.Money;
import org.junit.jupiter.api.Test;

import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.INR;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.inr;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PaymentTest {

    private Payment pendingPayment() {
        return new Payment("occ-1", inr("500.00"), PaymentMethodType.CARD, "idem-1");
    }

    @Test
    void shouldStartPendingWithZeroRefunded() {
        Payment payment = pendingPayment();

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(payment.getRefundedAmount()).isEqualTo(Money.zero(INR));
    }

    @Test
    void shouldMarkSuccessAndRejectSubsequentTerminalTransitions() {
        Payment payment = pendingPayment();

        payment.markSuccess("gw-1");
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.SUCCESS);
        assertThat(payment.getGatewayReference()).isEqualTo("gw-1");

        assertThatThrownBy(() -> payment.markFailed())
                .isInstanceOf(InvalidStateTransitionException.class);
        assertThatThrownBy(() -> payment.markSuccess("gw-2"))
                .isInstanceOf(InvalidStateTransitionException.class);
    }

    @Test
    void shouldSupportPartialThenFullRefund() {
        Payment payment = pendingPayment();
        payment.markSuccess("gw-1");

        payment.refund(inr("200.00"));
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PARTIALLY_REFUNDED);
        assertThat(payment.getRefundedAmount()).isEqualTo(inr("200.00"));

        payment.refund(inr("300.00"));
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.REFUNDED);
        assertThat(payment.getRefundedAmount()).isEqualTo(inr("500.00"));
    }

    @Test
    void shouldSupportFullRefundInOneStep() {
        Payment payment = pendingPayment();
        payment.markSuccess("gw-1");

        payment.refund(inr("500.00"));

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.REFUNDED);
        assertThat(payment.getRefundedAmount()).isEqualTo(inr("500.00"));
    }

    @Test
    void shouldRejectRefundExceedingPaidAmount() {
        Payment payment = pendingPayment();
        payment.markSuccess("gw-1");
        payment.refund(inr("300.00"));

        assertThatThrownBy(() -> payment.refund(inr("250.00")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("exceeds");
    }

    @Test
    void shouldRejectRefundOnPendingOrFailedOrFullyRefundedPayment() {
        Payment pending = pendingPayment();
        assertThatThrownBy(() -> pending.refund(inr("100.00")))
                .isInstanceOf(InvalidStateTransitionException.class);

        Payment failed = pendingPayment();
        failed.markFailed();
        assertThatThrownBy(() -> failed.refund(inr("100.00")))
                .isInstanceOf(InvalidStateTransitionException.class);

        Payment refunded = pendingPayment();
        refunded.markSuccess("gw-1");
        refunded.refund(inr("500.00"));
        assertThatThrownBy(() -> refunded.refund(inr("10.00")))
                .isInstanceOf(InvalidStateTransitionException.class);
    }
}
