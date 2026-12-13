package com.rupeek.maidbooking_interview.domain.booking;

import com.rupeek.maidbooking_interview.domain.maid.Maid;

public interface BookingStrategy {
    BookingType supports();
    Booking build(BookingCommand cmd, Maid maid);
}
