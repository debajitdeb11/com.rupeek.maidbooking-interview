package com.rupeek.maidbooking_interview.domain.payment;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PaymentMethodRegistryTest {

    @Test
    void shouldReturnRegisteredHandlerAndRejectUnsupportedPaymentMethod() {
        PaymentMethodHandler cardHandler = new CardPaymentHandler();
        PaymentMethodHandler upiHandler = new UpiPaymentHandler();
        PaymentMethodRegistry registry = new PaymentMethodRegistry(List.of(cardHandler, upiHandler));

        assertThat(registry.forType(PaymentMethodType.CARD)).isSameAs(cardHandler);
        assertThat(registry.forType(PaymentMethodType.UPI)).isSameAs(upiHandler);
        assertThatThrownBy(() -> registry.forType(PaymentMethodType.WALLET))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unsupported payment method");
    }
}
