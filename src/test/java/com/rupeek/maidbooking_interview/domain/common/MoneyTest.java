package com.rupeek.maidbooking_interview.domain.common;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.INR;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.USD;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.inr;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void shouldAddAmountsOfSameCurrency() {
        Money sum = inr("150.25").add(inr("49.75"));

        assertThat(sum).isEqualTo(inr("200.00"));
        assertThat(sum.getCurrency()).isEqualTo(INR);
    }

    @Test
    void shouldMultiplyByFactorWithHalfUpRounding() {
        Money result = inr("200.00").multiply(new BigDecimal("1.5"));
        Money rounded = inr("100.00").multiply(new BigDecimal("0.3333"));

        assertThat(result).isEqualTo(inr("300.00"));
        assertThat(rounded).isEqualTo(inr("33.33"));
    }

    @Test
    void shouldCalculatePercentageWithHalfUpRounding() {
        assertThat(inr("200.00").percentage(70)).isEqualTo(inr("140.00"));
        assertThat(inr("200.00").percentage(125)).isEqualTo(inr("250.00"));
        assertThat(inr("200.00").percentage(0)).isEqualTo(Money.zero(INR));
        assertThat(inr("1.05").percentage(50)).isEqualTo(inr("0.53"));
    }

    @Test
    void shouldRejectNegativeAmountOrFactor() {
        assertThatThrownBy(() -> new Money(new BigDecimal("-0.01"), INR))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> inr("100.00").multiply(new BigDecimal("-1")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> inr("100.00").percentage(-5))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectNullAmountOrCurrency() {
        assertThatThrownBy(() -> new Money(null, INR))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Money(BigDecimal.TEN, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectCurrencyMismatchOnAddAndCompare() {
        Money rupees = inr("100.00");
        Money dollars = new Money(new BigDecimal("100.00"), USD);

        assertThatThrownBy(() -> rupees.add(dollars))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Currency mismatch");
        assertThatThrownBy(() -> rupees.isGreaterThanOrEqualTo(dollars))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Currency mismatch");
    }

    @Test
    void shouldCompareAndDetectZero() {
        assertThat(Money.zero(INR).isZero()).isTrue();
        assertThat(inr("0.01").isZero()).isFalse();
        assertThat(inr("100.00").isGreaterThanOrEqualTo(inr("100.00"))).isTrue();
        assertThat(inr("100.00").isGreaterThanOrEqualTo(inr("99.99"))).isTrue();
        assertThat(inr("99.99").isGreaterThanOrEqualTo(inr("100.00"))).isFalse();
    }
}
