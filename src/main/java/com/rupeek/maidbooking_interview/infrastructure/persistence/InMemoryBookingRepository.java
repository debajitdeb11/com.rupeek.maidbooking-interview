package com.rupeek.maidbooking_interview.infrastructure.persistence;

import com.rupeek.maidbooking_interview.domain.booking.Booking;
import com.rupeek.maidbooking_interview.domain.booking.BookingRepository;
import com.rupeek.maidbooking_interview.domain.booking.BookingStatus;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryBookingRepository implements BookingRepository {
    private final Map<String, Booking> bookings = new ConcurrentHashMap<>();

    @Override
    public Booking save(Booking booking) {
        bookings.put(booking.getId(), booking);
        return booking;
    }

    @Override
    public Optional<Booking> findById(String id) {
        return Optional.ofNullable(bookings.get(id));
    }

    @Override
    public List<Booking> findActiveByMaidId(String maidId) {
        return bookings.values().stream()
                .filter(booking -> booking.getMaidId().equals(maidId))
                .filter(booking -> booking.getStatus() != BookingStatus.CANCELLED)
                .toList();
    }
}
