package com.rupeek.maidbooking_interview.domain.common;

import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.time.Duration;
import java.time.LocalDateTime;

@EqualsAndHashCode
public class TimeSlot {
    @Getter
    private final LocalDateTime startTime;
    @Getter
    private final LocalDateTime endTime;

    public TimeSlot(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("Start time and end time are required");
        }
        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public Duration getDuration() {
        return Duration.between(startTime, endTime);
    }

    // Slots that only touch at a boundary (10-11 and 11-12) do not overlap
    public boolean overlaps(TimeSlot other) {
        return startTime.isBefore(other.endTime) && other.startTime.isBefore(endTime);
    }

    public boolean contains(TimeSlot other) {
        return !other.startTime.isBefore(startTime) && !other.endTime.isAfter(endTime);
    }
}
