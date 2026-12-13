package com.rupeek.maidbooking_interview.domain.payment;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PaymentMethodHandlersTest {

    @Nested
    class CardPaymentHandlerTests {
        private final CardPaymentHandler handler = new CardPaymentHandler();

        @Test
        void shouldAcceptValidCardNumberAndCvv() {
            assertThatNoException().isThrownBy(() ->
                    handler.validate(Map.of("cardNumber", "4111111111111111", "cvv", "123")));
            assertThatNoException().isThrownBy(() ->
                    handler.validate(Map.of("cardNumber", "4111111111111", "cvv", "1234")));
        }

        @Test
        void shouldRejectInvalidOrMissingCardDetails() {
            assertThatThrownBy(() -> handler.validate(null))
                    .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> handler.validate(Map.of("cardNumber", "123456789012", "cvv", "123")))
                    .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> handler.validate(Map.of("cardNumber", "411111111111abcd", "cvv", "123")))
                    .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> handler.validate(Map.of("cardNumber", "4111111111111111", "cvv", "12")))
                    .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> handler.validate(Map.of("cardNumber", "4111111111111111", "cvv", "12345")))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    class UpiPaymentHandlerTests {
        private final UpiPaymentHandler handler = new UpiPaymentHandler();

        @Test
        void shouldAcceptValidUpiVpa() {
            assertThatNoException().isThrownBy(() -> handler.validate(Map.of("vpa", "alice@okaxis")));
            assertThatNoException().isThrownBy(() -> handler.validate(Map.of("vpa", "alice.b-1@ybl")));
        }

        @Test
        void shouldRejectInvalidOrMissingUpiVpa() {
            assertThatThrownBy(() -> handler.validate(null))
                    .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> handler.validate(Map.of("vpa", "a@okaxis")))
                    .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> handler.validate(Map.of("vpa", "alice@123")))
                    .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> handler.validate(Map.of("vpa", "alice-without-at")))
                    .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> handler.validate(Map.of("vpa", " ")))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    class WalletPaymentHandlerTests {
        private final WalletPaymentHandler handler = new WalletPaymentHandler();

        @Test
        void shouldAcceptValidWalletId() {
            assertThatNoException().isThrownBy(() -> handler.validate(Map.of("walletId", "wallet-001")));
        }

        @Test
        void shouldRejectMissingOrBlankWalletId() {
            Map<String, String> nullWallet = new HashMap<>();
            nullWallet.put("walletId", null);

            assertThatThrownBy(() -> handler.validate(null))
                    .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> handler.validate(nullWallet))
                    .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> handler.validate(Map.of("walletId", "   ")))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }
}
