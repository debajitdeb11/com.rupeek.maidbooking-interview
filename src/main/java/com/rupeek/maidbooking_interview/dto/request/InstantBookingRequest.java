package com.rupeek.maidbooking_interview.dto.request;

import com.rupeek.maidbooking_interview.domain.booking.BookingCommand;
import com.rupeek.maidbooking_interview.domain.booking.BookingType;

public final class InstantBookingRequest extends BaseBookingRequest implements CreateBookingRequest {
    @Override
    public BookingCommand toCommand() {
        return baseCommand(BookingType.INSTANT);
    }
}
