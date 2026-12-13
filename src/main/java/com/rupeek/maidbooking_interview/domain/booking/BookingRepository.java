package com.rupeek.maidbooking_interview.domain.booking;

import java.util.List;
import java.util.Optional;

public interface BookingRepository {
    Booking save(Booking booking);
    Optional<Booking> findById(String id);
    List<Booking> findActiveByMaidId(String maidId);
}
