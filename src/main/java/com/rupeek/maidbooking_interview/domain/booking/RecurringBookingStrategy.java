package com.rupeek.maidbooking_interview.domain.booking;

import com.rupeek.maidbooking_interview.domain.maid.Maid;
import com.rupeek.maidbooking_interview.domain.pricing.PricingStrategy;
import lombok.AllArgsConstructor;

import java.util.List;

@AllArgsConstructor
public class RecurringBookingStrategy implements BookingStrategy {
    private final PricingStrategy pricingStrategy;

    @Override
    public BookingType supports() {
        return BookingType.RECURRING;
    }

    @Override
    public Booking build(BookingCommand cmd, Maid maid) {
        RecurrenceRule rule = cmd.getRecurrenceRule();
        if (rule == null) {
            throw new IllegalArgumentException("A recurring booking needs a recurrence rule");
        }
        List<BookingOccurrence> occurrences = rule.generateSlots().stream()
                .map(slot -> new BookingOccurrence(slot, pricingStrategy.priceFor(maid, cmd.getServiceType(), slot)))
                .toList();

        return new RecurringBooking(cmd.getCustomerId(), cmd.getMaidId(), cmd.getServiceType(), rule, occurrences);
    }
}
