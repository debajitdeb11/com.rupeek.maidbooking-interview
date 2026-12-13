package com.rupeek.maidbooking_interview.domain.booking;

import com.rupeek.maidbooking_interview.domain.common.TimeSlot;
import lombok.Getter;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class RecurrenceRule {
    private static final int MAX_OCCURRENCES = 60;

    @Getter
    private final Set<DayOfWeek> days;
    @Getter
    private final LocalTime startTime;
    @Getter
    private final Duration duration;
    @Getter
    private final LocalDate startDate;
    @Getter
    private final LocalDate endDate;

    public RecurrenceRule(Set<DayOfWeek> days, LocalTime startTime, Duration duration,
                          LocalDate startDate, LocalDate endDate) {
        if (days == null || days.isEmpty() || startTime == null || duration == null
                || startDate == null || endDate == null) {
            throw new IllegalArgumentException("Days, start time, duration and date range are required");
        }
        if (duration.isZero() || duration.isNegative()) {
            throw new IllegalArgumentException("Duration must be positive");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }
        this.days = Set.copyOf(days);
        this.startTime = startTime;
        this.duration = duration;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public List<TimeSlot> generateSlots() {
        List<TimeSlot> slots = new ArrayList<>();
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            if (days.contains(date.getDayOfWeek())) {
                slots.add(slotOn(date));
            }
            if (slots.size() > MAX_OCCURRENCES) {
                throw new IllegalArgumentException("A recurring booking can have at most " + MAX_OCCURRENCES + " occurrences");
            }
        }
        if (slots.isEmpty()) {
            throw new IllegalArgumentException("The recurrence rule produces no occurrences");
        }
        return slots;
    }

    private TimeSlot slotOn(LocalDate date) {
        var start = date.atTime(startTime);
        return new TimeSlot(start, start.plus(duration));
    }
}
