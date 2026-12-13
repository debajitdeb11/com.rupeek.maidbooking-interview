package com.rupeek.maidbooking_interview.domain.common;

import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;

@EqualsAndHashCode
public class Money {
    private static final Currency DEFAULT_CURRENCY = Currency.getInstance("INR");

    @Getter
    private final BigDecimal amount;
    @Getter
    private final Currency currency;

    public Money(BigDecimal amount, Currency currency) {
        if (amount == null || currency == null) {
            throw new IllegalArgumentException("Amount and currency are required");
        }
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.currency = currency;
    }

    public static Money of(BigDecimal amount) {
        return new Money(amount, DEFAULT_CURRENCY);
    }

    public static Money zero(Currency currency) {
        return new Money(BigDecimal.ZERO, currency);
    }

    public Money add(Money money) {
        assertSameCurrency(money);
        return new Money(amount.add(money.amount), currency);
    }

    public Money multiply(BigDecimal factor) {
        return new Money(amount.multiply(factor), currency);
    }

    public Money percentage(int percent) {
        return multiply(BigDecimal.valueOf(percent).divide(BigDecimal.valueOf(100)));
    }

    public boolean isZero() {
        return amount.compareTo(BigDecimal.ZERO) == 0;
    }

    public boolean isGreaterThanOrEqualTo(Money money) {
        assertSameCurrency(money);
        return amount.compareTo(money.amount) >= 0;
    }

    private void assertSameCurrency(Money money) {
        if (!currency.equals(money.currency)) {
            throw new IllegalArgumentException("Currency mismatch: " + currency + " vs " + money.currency);
        }
    }
}
