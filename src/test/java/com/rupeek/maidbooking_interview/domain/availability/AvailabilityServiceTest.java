package com.rupeek.maidbooking_interview.domain.availability;

import com.rupeek.maidbooking_interview.domain.booking.BookingOccurrence;
import com.rupeek.maidbooking_interview.domain.booking.BookingRepository;
import com.rupeek.maidbooking_interview.domain.booking.ScheduledBooking;
import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import com.rupeek.maidbooking_interview.domain.common.TimeSlot;
import com.rupeek.maidbooking_interview.domain.maid.Maid;
import com.rupeek.maidbooking_interview.infrastructure.persistence.InMemoryBookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.DEFAULT_CUSTOMER_ID;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.MONDAY;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.defaultMaid;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.inr;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.slot;
import static org.assertj.core.api.Assertions.assertThat;

class AvailabilityServiceTest {

    private BookingRepository bookingRepository;
    private AvailabilityService availabilityService;
    private Maid maid;

    @BeforeEach
    void setUp() {
        bookingRepository = new InMemoryBookingRepository();
        availabilityService = new AvailabilityService(bookingRepository);
        maid = defaultMaid(); // works Mon-Fri 08:00-20:00
    }

    @Test
    void shouldRejectSlotOutsideWorkingHours() {
        TimeSlot tooEarly = slot(MONDAY, 7, 9);
        TimeSlot tooLate = slot(MONDAY, 19, 21);
        LocalDate saturday = MONDAY.plusDays(5);
        TimeSlot weekend = slot(saturday, 10, 12);

        assertThat(availabilityService.isAvailable(maid, tooEarly)).isFalse();
        assertThat(availabilityService.isAvailable(maid, tooLate)).isFalse();
        assertThat(availabilityService.isAvailable(maid, weekend)).isFalse();
    }

    @Test
    void shouldBeAvailableInsideWorkingHoursWhenNoBookingsExist() {
        assertThat(availabilityService.isAvailable(maid, slot(MONDAY, 10, 12))).isTrue();
    }

    @Test
    void shouldRejectOverlapWithUnpaidCreatedBooking() {
        ScheduledBooking unpaid = new ScheduledBooking(
                DEFAULT_CUSTOMER_ID,
                maid.getId(),
                ServiceType.CLEANING,
                new BookingOccurrence(slot(MONDAY, 10, 12), inr("400.00"))
        );
        bookingRepository.save(unpaid);

        assertThat(availabilityService.isAvailable(maid, slot(MONDAY, 11, 13))).isFalse();
    }

    @Test
    void shouldRejectOverlapWithPaidConfirmedBooking() {
        BookingOccurrence occurrence = new BookingOccurrence(slot(MONDAY, 10, 12), inr("400.00"));
        ScheduledBooking paid = new ScheduledBooking(
                DEFAULT_CUSTOMER_ID,
                maid.getId(),
                ServiceType.CLEANING,
                occurrence
        );
        paid.confirmOccurrence(occurrence.getId(), "pay-1");
        bookingRepository.save(paid);

        assertThat(availabilityService.isAvailable(maid, slot(MONDAY, 9, 11))).isFalse();
    }

    @Test
    void shouldAllowTouchingSlotsNextToExistingBooking() {
        ScheduledBooking existing = new ScheduledBooking(
                DEFAULT_CUSTOMER_ID,
                maid.getId(),
                ServiceType.CLEANING,
                new BookingOccurrence(slot(MONDAY, 10, 12), inr("400.00"))
        );
        bookingRepository.save(existing);

        assertThat(availabilityService.isAvailable(maid, slot(MONDAY, 8, 10))).isTrue();
        assertThat(availabilityService.isAvailable(maid, slot(MONDAY, 12, 14))).isTrue();
    }

    @Test
    void shouldFreeSlotWhenOccurrenceIsCancelled() {
        BookingOccurrence occurrence = new BookingOccurrence(slot(MONDAY, 10, 12), inr("400.00"));
        ScheduledBooking booking = new ScheduledBooking(
                DEFAULT_CUSTOMER_ID,
                maid.getId(),
                ServiceType.CLEANING,
                occurrence
        );
        booking.confirmOccurrence(occurrence.getId(), "pay-1");
        booking.cancelOccurrence(occurrence.getId());
        bookingRepository.save(booking);

        assertThat(availabilityService.isAvailable(maid, slot(MONDAY, 10, 12))).isTrue();
    }

    @Test
    void shouldRejectAllSlotsIfAnySingleSlotClashes() {
        LocalDate tuesday = MONDAY.plusDays(1);
        bookingRepository.save(new ScheduledBooking(
                DEFAULT_CUSTOMER_ID,
                maid.getId(),
                ServiceType.CLEANING,
                new BookingOccurrence(slot(tuesday, 10, 12), inr("400.00"))
        ));

        List<TimeSlot> requested = List.of(slot(MONDAY, 10, 12), slot(tuesday, 10, 12));

        assertThat(availabilityService.isAvailableForAll(maid, requested)).isFalse();
    }
}
