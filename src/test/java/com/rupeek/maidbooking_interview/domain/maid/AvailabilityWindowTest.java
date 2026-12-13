package com.rupeek.maidbooking_interview.domain.maid;

import com.rupeek.maidbooking_interview.domain.common.TimeSlot;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.MONDAY;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.slot;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AvailabilityWindowTest {

    private final AvailabilityWindow mondayWindow =
            new AvailabilityWindow(DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(18, 0));

    @Test
    void shouldCoverSlotsInsideAndAtWindowBoundaries() {
        TimeSlot inside = slot(MONDAY, 10, 12);
        TimeSlot exactBounds = slot(MONDAY, 9, 18);

        assertThat(mondayWindow.covers(inside)).isTrue();
        assertThat(mondayWindow.covers(exactBounds)).isTrue();
    }

    @Test
    void shouldRejectSlotsOutsideWorkingHours() {
        TimeSlot startsEarly = slot(MONDAY, 8, 10);
        TimeSlot endsLate = slot(MONDAY, 17, 19);
        TimeSlot completelyOutside = slot(MONDAY, 19, 21);

        assertThat(mondayWindow.covers(startsEarly)).isFalse();
        assertThat(mondayWindow.covers(endsLate)).isFalse();
        assertThat(mondayWindow.covers(completelyOutside)).isFalse();
    }

    @Test
    void shouldRejectSlotOnWrongDay() {
        LocalDate tuesday = MONDAY.plusDays(1);
        TimeSlot tuesdaySlot = slot(tuesday, 10, 12);

        assertThat(mondayWindow.covers(tuesdaySlot)).isFalse();
    }

    @Test
    void shouldRejectSlotSpanningMidnight() {
        AvailabilityWindow lateWindow =
                new AvailabilityWindow(DayOfWeek.MONDAY, LocalTime.of(20, 0), LocalTime.of(23, 59));
        TimeSlot overnight = new TimeSlot(MONDAY.atTime(22, 0), MONDAY.plusDays(1).atTime(1, 0));
        TimeSlot endsAtMidnight = new TimeSlot(MONDAY.atTime(22, 0), MONDAY.plusDays(1).atTime(0, 0));

        assertThat(lateWindow.covers(overnight)).isFalse();
        assertThat(lateWindow.covers(endsAtMidnight)).isFalse();
    }

    @Test
    void shouldRejectInvalidWindowBounds() {
        assertThatThrownBy(() -> new AvailabilityWindow(DayOfWeek.MONDAY, LocalTime.of(22, 0), LocalTime.of(2, 0)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new AvailabilityWindow(DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(9, 0)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
