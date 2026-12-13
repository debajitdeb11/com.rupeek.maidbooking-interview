package com.rupeek.maidbooking_interview.application;

import com.rupeek.maidbooking_interview.domain.availability.AvailabilityService;
import com.rupeek.maidbooking_interview.domain.booking.Booking;
import com.rupeek.maidbooking_interview.domain.booking.BookingCommand;
import com.rupeek.maidbooking_interview.domain.booking.BookingRepository;
import com.rupeek.maidbooking_interview.domain.booking.BookingStrategy;
import com.rupeek.maidbooking_interview.domain.booking.BookingStrategyRegistry;
import com.rupeek.maidbooking_interview.domain.common.ResourceNotFoundException;
import com.rupeek.maidbooking_interview.domain.common.SlotNotAvailableException;
import com.rupeek.maidbooking_interview.domain.maid.Maid;
import com.rupeek.maidbooking_interview.domain.maid.MaidRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class BookingService {
    private final MaidRepository maidRepository;
    private final BookingRepository bookingRepository;
    private final BookingStrategyRegistry strategyRegistry;
    private final AvailabilityService availabilityService;
    private final MaidLockManager lockManager;

    public Booking create(BookingCommand cmd) {
        Maid maid = maidRepository.findById(cmd.getMaidId())
                .orElseThrow(() -> new ResourceNotFoundException("Maid", cmd.getMaidId()));
        if (!maid.offers(cmd.getServiceType())) {
            throw new IllegalArgumentException("Maid does not offer " + cmd.getServiceType());
        }
        BookingStrategy strategy = strategyRegistry.forType(cmd.getBookingType());

        // Availability check and save must be one atomic step per maid
        return lockManager.withLock(maid.getId(), () -> {
            Booking booking = strategy.build(cmd, maid);
            if (!availabilityService.isAvailableForAll(maid, booking.activeSlots())) {
                throw new SlotNotAvailableException("Maid is not available for the requested time");
            }
            return bookingRepository.save(booking);
        });
    }

    public Booking get(String id) {
        return bookingRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Booking", id));
    }
}
