package com.rupeek.maidbooking_interview.domain.booking;

import com.rupeek.maidbooking_interview.domain.common.TimeSlot;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.MONDAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RecurrenceRuleTest {

    private static final Set<DayOfWeek> WEEKDAYS = Set.of(
            DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY,
            DayOfWeek.FRIDAY
    );

    @Test
    void shouldGenerateTenSlotsForEveryWeekdayOverTwoWeeks() {
        LocalDate twoWeeksEnd = MONDAY.plusDays(13); // Mon 2026-01-05 through Sun 2026-01-18
        RecurrenceRule rule = new RecurrenceRule(
                WEEKDAYS,
                LocalTime.of(9, 0),
                Duration.ofHours(1),
                MONDAY,
                twoWeeksEnd
        );

        List<TimeSlot> slots = rule.generateSlots();

        assertThat(slots).hasSize(10);
        assertThat(slots.getFirst().getStartTime()).isEqualTo(MONDAY.atTime(9, 0));
        assertThat(slots.getLast().getStartTime()).isEqualTo(MONDAY.plusDays(11).atTime(9, 0));
        assertThat(slots).allSatisfy(slot -> {
            assertThat(WEEKDAYS).contains(slot.getStartTime().getDayOfWeek());
            assertThat(slot.getDuration()).isEqualTo(Duration.ofHours(1));
        });
    }

    @Test
    void shouldRejectEndDateBeforeStartDate() {
        assertThatThrownBy(() -> new RecurrenceRule(
                WEEKDAYS,
                LocalTime.of(9, 0),
                Duration.ofHours(1),
                MONDAY,
                MONDAY.minusDays(1)
        )).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectNonPositiveDuration() {
        assertThatThrownBy(() -> new RecurrenceRule(
                WEEKDAYS,
                LocalTime.of(9, 0),
                Duration.ZERO,
                MONDAY,
                MONDAY.plusDays(7)
        )).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldAllowUpToSixtyOccurrencesAndRejectSixtyOne() {
        Set<DayOfWeek> allDays = EnumSet.allOf(DayOfWeek.class);
        RecurrenceRule sixtyRule = new RecurrenceRule(
                allDays,
                LocalTime.of(9, 0),
                Duration.ofHours(1),
                MONDAY,
                MONDAY.plusDays(59)
        );
        RecurrenceRule sixtyOneRule = new RecurrenceRule(
                allDays,
                LocalTime.of(9, 0),
                Duration.ofHours(1),
                MONDAY,
                MONDAY.plusDays(60)
        );

        assertThat(sixtyRule.generateSlots()).hasSize(60);
        assertThatThrownBy(sixtyOneRule::generateSlots)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("60");
    }

    @Test
    void shouldRejectRuleProducingZeroOccurrences() {
        RecurrenceRule rule = new RecurrenceRule(
                Set.of(DayOfWeek.MONDAY),
                LocalTime.of(9, 0),
                Duration.ofHours(1),
                MONDAY.plusDays(1), // Tuesday
                MONDAY.plusDays(2)  // Wednesday
        );

        assertThatThrownBy(rule::generateSlots)
                .isInstanceOf(IllegalArgumentException.class);
    }
}
