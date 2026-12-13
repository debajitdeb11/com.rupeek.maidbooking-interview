package com.rupeek.maidbooking_interview.domain.booking;

import com.rupeek.maidbooking_interview.domain.common.ServiceType;

import java.util.List;

public class ScheduledBooking extends Booking {
    public ScheduledBooking(String customerId, String maidId, ServiceType serviceType, BookingOccurrence occurrence) {
        super(customerId, maidId, serviceType, List.of(occurrence));
    }

    @Override
    public BookingType type() {
        return BookingType.SCHEDULED;
    }
}
