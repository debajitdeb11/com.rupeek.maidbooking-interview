package com.rupeek.maidbooking_interview.domain.booking;

import com.rupeek.maidbooking_interview.domain.common.InvalidStateTransitionException;
import com.rupeek.maidbooking_interview.domain.common.ResourceNotFoundException;
import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.DEFAULT_CUSTOMER_ID;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.DEFAULT_MAID_ID;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.MONDAY;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.inr;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.slot;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BookingTest {

    private RecurringBooking twoDayBooking() {
        BookingOccurrence day1 = new BookingOccurrence(slot(MONDAY, 10, 11), inr("200.00"));
        BookingOccurrence day2 = new BookingOccurrence(slot(MONDAY.plusDays(1), 10, 11), inr("200.00"));
        RecurrenceRule rule = new RecurrenceRule(
                Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY),
                LocalTime.of(10, 0),
                Duration.ofHours(1),
                MONDAY,
                MONDAY.plusDays(1)
        );
        return new RecurringBooking(DEFAULT_CUSTOMER_ID, DEFAULT_MAID_ID, ServiceType.CLEANING, rule, List.of(day1, day2));
    }

    @Test
    void shouldDerivePendingPaymentAndConfirmedStatusesFromOccurrences() {
        RecurringBooking booking = twoDayBooking();
        BookingOccurrence first = booking.getOccurrences().get(0);
        BookingOccurrence second = booking.getOccurrences().get(1);

        assertThat(booking.getStatus()).isEqualTo(BookingStatus.PENDING_PAYMENT);

        booking.confirmOccurrence(first.getId(), "pay-1");
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.PENDING_PAYMENT);

        booking.confirmOccurrence(second.getId(), "pay-2");
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
    }

    @Test
    void shouldDerivePartiallyCancelledAndCancelledStatuses() {
        RecurringBooking booking = twoDayBooking();
        BookingOccurrence first = booking.getOccurrences().get(0);
        BookingOccurrence second = booking.getOccurrences().get(1);

        booking.confirmOccurrence(first.getId(), "pay-1");
        booking.confirmOccurrence(second.getId(), "pay-2");

        booking.cancelOccurrence(first.getId());
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.PARTIALLY_CANCELLED);
        assertThat(booking.activeSlots()).containsExactly(second.getSlot());

        booking.cancelOccurrence(second.getId());
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CANCELLED);
        assertThat(booking.activeSlots()).isEmpty();
    }

    @Test
    void shouldRejectCancellingSameOccurrenceTwice() {
        RecurringBooking booking = twoDayBooking();
        String firstId = booking.getOccurrences().getFirst().getId();

        booking.cancelOccurrence(firstId);

        assertThatThrownBy(() -> booking.cancelOccurrence(firstId))
                .isInstanceOf(InvalidStateTransitionException.class);
    }

    @Test
    void shouldCancelAllActiveOccurrencesAndRejectWhenNoneActive() {
        RecurringBooking booking = twoDayBooking();
        BookingOccurrence first = booking.getOccurrences().get(0);
        BookingOccurrence second = booking.getOccurrences().get(1);
        booking.confirmOccurrence(first.getId(), "pay-1");

        List<BookingOccurrence> cancelled = booking.cancelAll();

        assertThat(cancelled).containsExactly(first, second);
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CANCELLED);
        assertThat(booking.activeSlots()).isEmpty();

        assertThatThrownBy(booking::cancelAll)
                .isInstanceOf(InvalidStateTransitionException.class);
    }

    @Test
    void shouldThrowResourceNotFoundForUnknownOccurrenceId() {
        RecurringBooking booking = twoDayBooking();

        assertThatThrownBy(() -> booking.findOccurrence("missing-id"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
