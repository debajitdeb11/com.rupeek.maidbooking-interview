package com.rupeek.maidbooking_interview.domain.maid;

import com.rupeek.maidbooking_interview.domain.common.TimeSlot;
import lombok.Getter;

import java.time.DayOfWeek;
import java.time.LocalTime;

public class AvailabilityWindow {
    @Getter
    private final DayOfWeek day;
    @Getter
    private final LocalTime from;
    @Getter
    private final LocalTime to;

    public AvailabilityWindow(DayOfWeek day, LocalTime from, LocalTime to) {
        if (day == null || from == null || to == null) {
            throw new IllegalArgumentException("Day, from and to are required");
        }
        if (!from.isBefore(to)) {
            throw new IllegalArgumentException("Window start must be before its end");
        }
        this.day = day;
        this.from = from;
        this.to = to;
    }

    // A slot is covered only if it starts and ends on this window's day, within its hours
    public boolean covers(TimeSlot slot) {
        boolean sameDay = slot.getStartTime().toLocalDate().equals(slot.getEndTime().toLocalDate());
        return sameDay
                && slot.getStartTime().getDayOfWeek() == day
                && !slot.getStartTime().toLocalTime().isBefore(from)
                && !slot.getEndTime().toLocalTime().isAfter(to);
    }
}
