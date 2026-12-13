package com.rupeek.maidbooking_interview.domain.booking;

import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import lombok.Getter;

import java.util.List;

public class RecurringBooking extends Booking {
    @Getter
    private final RecurrenceRule rule;

    public RecurringBooking(String customerId, String maidId, ServiceType serviceType,
                            RecurrenceRule rule, List<BookingOccurrence> occurrences) {
        super(customerId, maidId, serviceType, occurrences);
        this.rule = rule;
    }

    @Override
    public BookingType type() {
        return BookingType.RECURRING;
    }
}
