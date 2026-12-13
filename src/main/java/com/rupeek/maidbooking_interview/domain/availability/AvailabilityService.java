package com.rupeek.maidbooking_interview.domain.availability;

import com.rupeek.maidbooking_interview.domain.booking.BookingRepository;
import com.rupeek.maidbooking_interview.domain.common.TimeSlot;
import com.rupeek.maidbooking_interview.domain.maid.Maid;
import lombok.AllArgsConstructor;

import java.util.List;

// Single source of truth for "is this maid free?". Used by both search and booking.
@AllArgsConstructor
public class AvailabilityService {
    private final BookingRepository bookingRepository;

    public boolean isAvailable(Maid maid, TimeSlot slot) {
        return isAvailableForAll(maid, List.of(slot));
    }

    // Free means: inside a working window AND not overlapping any active (unpaid or paid) occurrence
    public boolean isAvailableForAll(Maid maid, List<TimeSlot> slots) {
        if (!slots.stream().allMatch(maid::worksDuring)) {
            return false;
        }
        List<TimeSlot> busySlots = bookingRepository.findActiveByMaidId(maid.getId()).stream()
                .flatMap(booking -> booking.activeSlots().stream())
                .toList();

        return slots.stream().noneMatch(slot -> busySlots.stream().anyMatch(slot::overlaps));
    }

}
