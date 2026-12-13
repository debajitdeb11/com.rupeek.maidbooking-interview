package com.rupeek.maidbooking_interview.domain.booking;

import com.rupeek.maidbooking_interview.domain.common.TimeSlot;
import com.rupeek.maidbooking_interview.domain.maid.Maid;
import com.rupeek.maidbooking_interview.domain.pricing.PricingStrategy;
import lombok.AllArgsConstructor;

import java.time.Clock;
import java.time.LocalDateTime;

@AllArgsConstructor
public class InstantBookingStrategy implements BookingStrategy {
    private final Clock clock;
    private final PricingStrategy pricingStrategy;

    @Override
    public BookingType supports() {
        return BookingType.INSTANT;
    }

    @Override
    public Booking build(BookingCommand cmd, Maid maid) {
        LocalDateTime now = LocalDateTime.now(clock);
        TimeSlot slot = new TimeSlot(now, now.plus(cmd.getDuration()));
        BookingOccurrence occurrence = new BookingOccurrence(slot, pricingStrategy.priceFor(maid, cmd.getServiceType(), slot));

        return new InstantBooking(cmd.getCustomerId(), cmd.getMaidId(), cmd.getServiceType(), occurrence);
    }
}
