package com.rupeek.maidbooking_interview.domain.cancellation;

import com.rupeek.maidbooking_interview.domain.booking.BookingOccurrence;
import com.rupeek.maidbooking_interview.domain.common.Money;
import com.rupeek.maidbooking_interview.domain.payment.Payment;
import com.rupeek.maidbooking_interview.domain.payment.PaymentMethodType;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.INR;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.MONDAY;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.ZONE;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.inr;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.slot;
import static org.assertj.core.api.Assertions.assertThat;

class TimeBasedCancellationPolicyTest {

    private final TimeBasedCancellationPolicy policy = new TimeBasedCancellationPolicy(ZONE);
    private final LocalDate tuesday = MONDAY.plusDays(1);
    private final BookingOccurrence occurrence = new BookingOccurrence(slot(tuesday, 10, 11), inr("1000.00"));
    private final Payment payment = new Payment(occurrence.getId(), inr("1000.00"), PaymentMethodType.UPI, "key-1");

    private Instant at(LocalDateTime dateTime) {
        return dateTime.atZone(ZONE).toInstant();
    }

    @Test
    void shouldRefundFullAmountAtTwentyFourHoursOrMoreBeforeStart() {
        assertThat(policy.refundAmount(occurrence, payment, at(tuesday.atTime(10, 0).minusHours(24))))
                .isEqualTo(inr("1000.00"));
        assertThat(policy.refundAmount(occurrence, payment, at(tuesday.atTime(10, 0).minusHours(30))))
                .isEqualTo(inr("1000.00"));
    }

    @Test
    void shouldRefundSeventyPercentBetweenTwelveAndUnderTwentyFourHours() {
        assertThat(policy.refundAmount(occurrence, payment, at(tuesday.atTime(10, 0).minusHours(24).plusMinutes(1))))
                .isEqualTo(inr("700.00"));
        assertThat(policy.refundAmount(occurrence, payment, at(tuesday.atTime(10, 0).minusHours(12))))
                .isEqualTo(inr("700.00"));
    }

    @Test
    void shouldRefundThirtyPercentBetweenTwoAndUnderTwelveHours() {
        assertThat(policy.refundAmount(occurrence, payment, at(tuesday.atTime(10, 0).minusHours(12).plusMinutes(1))))
                .isEqualTo(inr("300.00"));
        assertThat(policy.refundAmount(occurrence, payment, at(tuesday.atTime(10, 0).minusHours(2))))
                .isEqualTo(inr("300.00"));
    }

    @Test
    void shouldRefundZeroUnderTwoHoursOrAfterSlotStart() {
        assertThat(policy.refundAmount(occurrence, payment, at(tuesday.atTime(10, 0).minusHours(2).plusMinutes(1))))
                .isEqualTo(Money.zero(INR));
        assertThat(policy.refundAmount(occurrence, payment, at(tuesday.atTime(10, 30))))
                .isEqualTo(Money.zero(INR));
    }
}
