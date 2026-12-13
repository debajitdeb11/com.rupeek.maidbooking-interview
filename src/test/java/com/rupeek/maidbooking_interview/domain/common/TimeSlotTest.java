package com.rupeek.maidbooking_interview.domain.common;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;

import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.MONDAY;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.slot;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TimeSlotTest {

    @Test
    void shouldRejectEqualStartAndEndTime() {
        LocalDateTime time = MONDAY.atTime(10, 0);

        assertThatThrownBy(() -> new TimeSlot(time, time))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectStartAfterEndTime() {
        LocalDateTime start = MONDAY.atTime(12, 0);
        LocalDateTime end = MONDAY.atTime(10, 0);

        assertThatThrownBy(() -> new TimeSlot(start, end))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectNullBoundaries() {
        LocalDateTime time = MONDAY.atTime(10, 0);

        assertThatThrownBy(() -> new TimeSlot(null, time))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new TimeSlot(time, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldDetectOverlappingSlots() {
        TimeSlot morning = slot(MONDAY, 10, 12);
        TimeSlot partialOverlap = slot(MONDAY, 11, 13);
        TimeSlot identical = slot(MONDAY, 10, 12);
        TimeSlot inner = slot(MONDAY, 10, 30, 11, 30);

        assertThat(morning.overlaps(partialOverlap)).isTrue();
        assertThat(partialOverlap.overlaps(morning)).isTrue();
        assertThat(morning.overlaps(identical)).isTrue();
        assertThat(morning.overlaps(inner)).isTrue();
        assertThat(inner.overlaps(morning)).isTrue();
    }

    @Test
    void shouldNotConsiderTouchingSlotsAsOverlapping() {
        TimeSlot first = slot(MONDAY, 10, 11);
        TimeSlot second = slot(MONDAY, 11, 12);
        TimeSlot later = slot(MONDAY, 13, 14);

        assertThat(first.overlaps(second)).isFalse();
        assertThat(second.overlaps(first)).isFalse();
        assertThat(first.overlaps(later)).isFalse();
    }

    @Test
    void shouldEvaluateContainmentAccurately() {
        TimeSlot outer = slot(MONDAY, 9, 13);
        TimeSlot inner = slot(MONDAY, 10, 12);
        TimeSlot same = slot(MONDAY, 9, 13);
        TimeSlot spillsBefore = slot(MONDAY, 8, 12);
        TimeSlot spillsAfter = slot(MONDAY, 10, 14);

        assertThat(outer.contains(inner)).isTrue();
        assertThat(outer.contains(same)).isTrue();
        assertThat(outer.contains(spillsBefore)).isFalse();
        assertThat(outer.contains(spillsAfter)).isFalse();
    }

    @Test
    void shouldComputeDuration() {
        TimeSlot ninetyMinutes = slot(MONDAY, 10, 0, 11, 30);

        assertThat(ninetyMinutes.getDuration()).isEqualTo(Duration.ofMinutes(90));
    }
}
