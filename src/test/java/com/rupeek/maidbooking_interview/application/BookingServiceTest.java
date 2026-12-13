package com.rupeek.maidbooking_interview.application;

import com.rupeek.maidbooking_interview.domain.availability.AvailabilityService;
import com.rupeek.maidbooking_interview.domain.booking.Booking;
import com.rupeek.maidbooking_interview.domain.booking.BookingRepository;
import com.rupeek.maidbooking_interview.domain.booking.BookingStatus;
import com.rupeek.maidbooking_interview.domain.booking.BookingStrategyRegistry;
import com.rupeek.maidbooking_interview.domain.booking.BookingType;
import com.rupeek.maidbooking_interview.domain.booking.InstantBookingStrategy;
import com.rupeek.maidbooking_interview.domain.booking.RecurrenceRule;
import com.rupeek.maidbooking_interview.domain.booking.RecurringBookingStrategy;
import com.rupeek.maidbooking_interview.domain.booking.ScheduledBookingStrategy;
import com.rupeek.maidbooking_interview.domain.common.ResourceNotFoundException;
import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import com.rupeek.maidbooking_interview.domain.common.SlotNotAvailableException;
import com.rupeek.maidbooking_interview.domain.maid.Maid;
import com.rupeek.maidbooking_interview.domain.maid.MaidRepository;
import com.rupeek.maidbooking_interview.domain.pricing.FlatHourlyPricingStrategy;
import com.rupeek.maidbooking_interview.domain.pricing.PricingStrategy;
import com.rupeek.maidbooking_interview.infrastructure.persistence.InMemoryBookingRepository;
import com.rupeek.maidbooking_interview.infrastructure.persistence.InMemoryMaidRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.FIXED_CLOCK;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.MONDAY;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.defaultMaid;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.inr;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.instantCommand;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.recurringCommand;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.scheduledCommand;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BookingServiceTest {

    private MaidRepository maidRepository;
    private BookingRepository bookingRepository;
    private BookingService bookingService;
    private Maid maid;

    @BeforeEach
    void setUp() {
        maidRepository = new InMemoryMaidRepository();
        bookingRepository = new InMemoryBookingRepository();
        PricingStrategy pricingStrategy = new FlatHourlyPricingStrategy();
        BookingStrategyRegistry registry = new BookingStrategyRegistry(List.of(
                new InstantBookingStrategy(FIXED_CLOCK, pricingStrategy),
                new ScheduledBookingStrategy(FIXED_CLOCK, pricingStrategy),
                new RecurringBookingStrategy(pricingStrategy)
        ));
        bookingService = new BookingService(
                maidRepository,
                bookingRepository,
                registry,
                new AvailabilityService(bookingRepository),
                new MaidLockManager()
        );
        maid = maidRepository.save(defaultMaid());
    }

    @Test
    void shouldCreateScheduledBookingAndRetrieveIt() {
        Booking created = bookingService.create(
                scheduledCommand(maid.getId(), ServiceType.CLEANING, MONDAY.atTime(10, 0), Duration.ofHours(2))
        );

        assertThat(created.type()).isEqualTo(BookingType.SCHEDULED);
        assertThat(created.getStatus()).isEqualTo(BookingStatus.PENDING_PAYMENT);
        assertThat(created.getOccurrences()).hasSize(1);
        assertThat(created.getOccurrences().getFirst().getPrice()).isEqualTo(inr("400.00"));
        assertThat(bookingService.get(created.getId())).isSameAs(created);
    }

    @Test
    void shouldCreateInstantBookingAtClockNow() {
        Booking created = bookingService.create(
                instantCommand(maid.getId(), ServiceType.CLEANING, Duration.ofHours(1))
        );

        assertThat(created.type()).isEqualTo(BookingType.INSTANT);
        assertThat(created.getOccurrences().getFirst().getSlot().getStartTime())
                .isEqualTo(LocalDateTime.now(FIXED_CLOCK));
    }

    @Test
    void shouldRejectOverlappingSecondBooking() {
        bookingService.create(
                scheduledCommand(maid.getId(), ServiceType.CLEANING, MONDAY.atTime(10, 0), Duration.ofHours(2))
        );

        assertThatThrownBy(() -> bookingService.create(
                scheduledCommand(maid.getId(), ServiceType.CLEANING, MONDAY.atTime(11, 0), Duration.ofHours(2))
        )).isInstanceOf(SlotNotAvailableException.class);
    }

    @Test
    void shouldAllowTouchingSecondBooking() {
        bookingService.create(
                scheduledCommand(maid.getId(), ServiceType.CLEANING, MONDAY.atTime(10, 0), Duration.ofHours(2))
        );

        Booking next = bookingService.create(
                scheduledCommand(maid.getId(), ServiceType.CLEANING, MONDAY.atTime(12, 0), Duration.ofHours(1))
        );

        assertThat(bookingRepository.findActiveByMaidId(maid.getId())).hasSize(2);
        assertThat(next.getOccurrences().getFirst().getSlot().getStartTime()).isEqualTo(MONDAY.atTime(12, 0));
    }

    @Test
    void shouldRejectWholeRecurringSeriesIfOneOccurrenceClashesAndSaveNothing() {
        Booking existing = bookingService.create(
                scheduledCommand(maid.getId(), ServiceType.CLEANING, MONDAY.plusDays(2).atTime(10, 0), Duration.ofHours(1))
        );
        RecurrenceRule rule = new RecurrenceRule(
                Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY),
                LocalTime.of(10, 0),
                Duration.ofHours(1),
                MONDAY,
                MONDAY.plusDays(4)
        );

        assertThatThrownBy(() -> bookingService.create(recurringCommand(maid.getId(), ServiceType.CLEANING, rule)))
                .isInstanceOf(SlotNotAvailableException.class);

        assertThat(bookingRepository.findActiveByMaidId(maid.getId())).containsExactly(existing);
    }

    @Test
    void shouldRejectWhenMaidDoesNotOfferService() {
        assertThatThrownBy(() -> bookingService.create(
                scheduledCommand(maid.getId(), ServiceType.COOKING, MONDAY.atTime(10, 0), Duration.ofHours(1))
        )).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowResourceNotFoundForUnknownMaidOrBooking() {
        assertThatThrownBy(() -> bookingService.create(
                scheduledCommand("unknown-maid", ServiceType.CLEANING, MONDAY.atTime(10, 0), Duration.ofHours(1))
        )).isInstanceOf(ResourceNotFoundException.class);

        assertThatThrownBy(() -> bookingService.get("unknown-booking"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
