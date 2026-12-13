package com.rupeek.maidbooking_interview.domain.booking;

import com.rupeek.maidbooking_interview.domain.common.TimeSlot;
import com.rupeek.maidbooking_interview.domain.maid.Maid;
import com.rupeek.maidbooking_interview.domain.pricing.PricingStrategy;
import lombok.AllArgsConstructor;

import java.time.Clock;
import java.time.LocalDateTime;

@AllArgsConstructor
public class ScheduledBookingStrategy implements BookingStrategy {
    private final Clock clock;
    private final PricingStrategy pricingStrategy;

    @Override
    public BookingType supports() {
        return BookingType.SCHEDULED;
    }

    @Override
    public Booking build(BookingCommand cmd, Maid maid) {
        if (cmd.getStart() == null || !cmd.getStart().isAfter(LocalDateTime.now(clock))) {
            throw new IllegalArgumentException("A scheduled booking must start in the future");
        }
        TimeSlot slot = new TimeSlot(cmd.getStart(), cmd.getStart().plus(cmd.getDuration()));
        BookingOccurrence occurrence = new BookingOccurrence(slot, pricingStrategy.priceFor(maid, cmd.getServiceType(), slot));

        return new ScheduledBooking(cmd.getCustomerId(), cmd.getMaidId(), cmd.getServiceType(), occurrence);
    }
}
