package com.rupeek.maidbooking_interview.domain.booking;

import com.rupeek.maidbooking_interview.domain.common.InvalidStateTransitionException;
import org.junit.jupiter.api.Test;

import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.MONDAY;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.inr;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.slot;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BookingOccurrenceTest {

    @Test
    void shouldStartInCreatedStatusAndBlockSlot() {
        BookingOccurrence occurrence = new BookingOccurrence(slot(MONDAY, 10, 11), inr("200.00"));

        assertThat(occurrence.getStatus()).isEqualTo(OccurrenceStatus.CREATED);
        assertThat(occurrence.blocksSlot()).isTrue();
        assertThat(occurrence.getPaymentId()).isNull();
    }

    @Test
    void shouldTransitionFromCreatedToConfirmedToCompleted() {
        BookingOccurrence occurrence = new BookingOccurrence(slot(MONDAY, 10, 11), inr("200.00"));

        occurrence.confirm("pay-1");
        assertThat(occurrence.getStatus()).isEqualTo(OccurrenceStatus.CONFIRMED);
        assertThat(occurrence.getPaymentId()).isEqualTo("pay-1");
        assertThat(occurrence.blocksSlot()).isTrue();

        occurrence.complete();
        assertThat(occurrence.getStatus()).isEqualTo(OccurrenceStatus.COMPLETED);
        assertThat(occurrence.blocksSlot()).isFalse();
    }

    @Test
    void shouldAllowCancellingFromCreatedOrConfirmedAndReleaseSlot() {
        BookingOccurrence createdOccurrence = new BookingOccurrence(slot(MONDAY, 10, 11), inr("200.00"));
        BookingOccurrence confirmedOccurrence = new BookingOccurrence(slot(MONDAY, 12, 13), inr("200.00"));
        confirmedOccurrence.confirm("pay-1");

        createdOccurrence.cancel();
        confirmedOccurrence.cancel();

        assertThat(createdOccurrence.getStatus()).isEqualTo(OccurrenceStatus.CANCELLED);
        assertThat(createdOccurrence.blocksSlot()).isFalse();
        assertThat(confirmedOccurrence.getStatus()).isEqualTo(OccurrenceStatus.CANCELLED);
        assertThat(confirmedOccurrence.blocksSlot()).isFalse();
    }

    @Test
    void shouldRejectCancellingTwice() {
        BookingOccurrence occurrence = new BookingOccurrence(slot(MONDAY, 10, 11), inr("200.00"));
        occurrence.cancel();

        assertThatThrownBy(occurrence::cancel)
                .isInstanceOf(InvalidStateTransitionException.class);
    }

    @Test
    void shouldRejectInvalidStateTransitions() {
        BookingOccurrence created = new BookingOccurrence(slot(MONDAY, 10, 11), inr("200.00"));
        assertThatThrownBy(created::complete)
                .isInstanceOf(InvalidStateTransitionException.class);

        BookingOccurrence cancelled = new BookingOccurrence(slot(MONDAY, 12, 13), inr("200.00"));
        cancelled.cancel();
        assertThatThrownBy(() -> cancelled.confirm("pay-1"))
                .isInstanceOf(InvalidStateTransitionException.class);
        assertThatThrownBy(cancelled::complete)
                .isInstanceOf(InvalidStateTransitionException.class);

        BookingOccurrence completed = new BookingOccurrence(slot(MONDAY, 14, 15), inr("200.00"));
        completed.confirm("pay-2");
        completed.complete();
        assertThatThrownBy(completed::cancel)
                .isInstanceOf(InvalidStateTransitionException.class);
        assertThatThrownBy(() -> completed.confirm("pay-3"))
                .isInstanceOf(InvalidStateTransitionException.class);
    }
}
