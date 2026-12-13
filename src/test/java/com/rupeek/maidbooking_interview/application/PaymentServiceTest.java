package com.rupeek.maidbooking_interview.application;

import com.rupeek.maidbooking_interview.domain.availability.AvailabilityService;
import com.rupeek.maidbooking_interview.domain.booking.Booking;
import com.rupeek.maidbooking_interview.domain.booking.BookingOccurrence;
import com.rupeek.maidbooking_interview.domain.booking.BookingRepository;
import com.rupeek.maidbooking_interview.domain.booking.BookingStatus;
import com.rupeek.maidbooking_interview.domain.booking.BookingStrategyRegistry;
import com.rupeek.maidbooking_interview.domain.booking.OccurrenceStatus;
import com.rupeek.maidbooking_interview.domain.booking.RecurrenceRule;
import com.rupeek.maidbooking_interview.domain.booking.RecurringBookingStrategy;
import com.rupeek.maidbooking_interview.domain.booking.ScheduledBookingStrategy;
import com.rupeek.maidbooking_interview.domain.common.InvalidStateTransitionException;
import com.rupeek.maidbooking_interview.domain.common.PaymentFailedException;
import com.rupeek.maidbooking_interview.domain.common.ResourceNotFoundException;
import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import com.rupeek.maidbooking_interview.domain.maid.Maid;
import com.rupeek.maidbooking_interview.domain.maid.MaidRepository;
import com.rupeek.maidbooking_interview.domain.payment.CardPaymentHandler;
import com.rupeek.maidbooking_interview.domain.payment.Payment;
import com.rupeek.maidbooking_interview.domain.payment.PaymentMethodRegistry;
import com.rupeek.maidbooking_interview.domain.payment.PaymentMethodType;
import com.rupeek.maidbooking_interview.domain.payment.PaymentRepository;
import com.rupeek.maidbooking_interview.domain.payment.PaymentStatus;
import com.rupeek.maidbooking_interview.domain.payment.UpiPaymentHandler;
import com.rupeek.maidbooking_interview.domain.payment.WalletPaymentHandler;
import com.rupeek.maidbooking_interview.domain.pricing.FlatHourlyPricingStrategy;
import com.rupeek.maidbooking_interview.domain.pricing.PricingStrategy;
import com.rupeek.maidbooking_interview.fixtures.CountingPaymentGateway;
import com.rupeek.maidbooking_interview.infrastructure.persistence.InMemoryBookingRepository;
import com.rupeek.maidbooking_interview.infrastructure.persistence.InMemoryMaidRepository;
import com.rupeek.maidbooking_interview.infrastructure.persistence.InMemoryPaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.FIXED_CLOCK;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.MONDAY;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.defaultMaid;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.failingCardDetails;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.recurringCommand;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.scheduledCommand;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.validCardDetails;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.validUpiDetails;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PaymentServiceTest {

    private BookingRepository bookingRepository;
    private PaymentRepository paymentRepository;
    private CountingPaymentGateway paymentGateway;
    private BookingService bookingService;
    private PaymentService paymentService;
    private Maid maid;

    @BeforeEach
    void setUp() {
        MaidRepository maidRepository = new InMemoryMaidRepository();
        bookingRepository = new InMemoryBookingRepository();
        paymentRepository = new InMemoryPaymentRepository();
        paymentGateway = new CountingPaymentGateway();
        MaidLockManager lockManager = new MaidLockManager();

        PricingStrategy pricingStrategy = new FlatHourlyPricingStrategy();
        BookingStrategyRegistry bookingRegistry = new BookingStrategyRegistry(List.of(
                new ScheduledBookingStrategy(FIXED_CLOCK, pricingStrategy),
                new RecurringBookingStrategy(pricingStrategy)
        ));
        bookingService = new BookingService(
                maidRepository,
                bookingRepository,
                bookingRegistry,
                new AvailabilityService(bookingRepository),
                lockManager
        );

        PaymentMethodRegistry methodRegistry = new PaymentMethodRegistry(List.of(
                new CardPaymentHandler(),
                new UpiPaymentHandler(),
                new WalletPaymentHandler()
        ));
        paymentService = new PaymentService(
                bookingRepository,
                paymentRepository,
                methodRegistry,
                paymentGateway,
                lockManager
        );
        maid = maidRepository.save(defaultMaid());
    }

    private Booking createScheduledBooking() {
        return bookingService.create(
                scheduledCommand(maid.getId(), ServiceType.CLEANING, MONDAY.atTime(10, 0), Duration.ofHours(1))
        );
    }

    @Test
    void shouldConfirmOccurrenceAndBookingStatusOnSuccessfulPayment() {
        Booking booking = createScheduledBooking();
        String occurrenceId = booking.getOccurrences().getFirst().getId();

        Payment payment = paymentService.pay(
                booking.getId(),
                occurrenceId,
                PaymentMethodType.UPI,
                validUpiDetails(),
                "idem-success-1"
        );

        Booking saved = bookingRepository.findById(booking.getId()).orElseThrow();
        BookingOccurrence occurrence = saved.findOccurrence(occurrenceId);
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.SUCCESS);
        assertThat(payment.getGatewayReference()).isNotBlank();
        assertThat(occurrence.getStatus()).isEqualTo(OccurrenceStatus.CONFIRMED);
        assertThat(occurrence.getPaymentId()).isEqualTo(payment.getId());
        assertThat(saved.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
    }

    @Test
    void shouldReturnSamePaymentAndChargeOnceForSameIdempotencyKey() {
        Booking booking = createScheduledBooking();
        String occurrenceId = booking.getOccurrences().getFirst().getId();

        Payment first = paymentService.pay(
                booking.getId(), occurrenceId, PaymentMethodType.CARD, validCardDetails(), "idem-repeat"
        );
        Payment second = paymentService.pay(
                booking.getId(), occurrenceId, PaymentMethodType.CARD, validCardDetails(), "idem-repeat"
        );

        assertThat(second).isSameAs(first);
        assertThat(paymentGateway.getChargeCalls()).isEqualTo(1);
    }

    @Test
    void shouldRejectReusingIdempotencyKeyForDifferentOccurrence() {
        Booking booking = bookingService.create(recurringCommand(
                maid.getId(),
                ServiceType.CLEANING,
                new RecurrenceRule(
                        Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY),
                        LocalTime.of(10, 0),
                        Duration.ofHours(1),
                        MONDAY,
                        MONDAY.plusDays(1)
                )
        ));
        String firstOccurrenceId = booking.getOccurrences().get(0).getId();
        String secondOccurrenceId = booking.getOccurrences().get(1).getId();

        paymentService.pay(booking.getId(), firstOccurrenceId, PaymentMethodType.UPI, validUpiDetails(), "shared-key");

        assertThatThrownBy(() -> paymentService.pay(
                booking.getId(), secondOccurrenceId, PaymentMethodType.UPI, validUpiDetails(), "shared-key"
        )).isInstanceOf(IllegalArgumentException.class);
        assertThat(paymentGateway.getChargeCalls()).isEqualTo(1);
    }

    @Test
    void shouldMarkPaymentFailedAndKeepOccurrenceCreatedOnGatewayFailure() {
        Booking booking = createScheduledBooking();
        String occurrenceId = booking.getOccurrences().getFirst().getId();

        assertThatThrownBy(() -> paymentService.pay(
                booking.getId(),
                occurrenceId,
                PaymentMethodType.CARD,
                failingCardDetails(),
                "idem-fail-1"
        )).isInstanceOf(PaymentFailedException.class);

        Payment savedPayment = paymentRepository.findByIdempotencyKey("idem-fail-1").orElseThrow();
        Booking savedBooking = bookingRepository.findById(booking.getId()).orElseThrow();
        assertThat(savedPayment.getStatus()).isEqualTo(PaymentStatus.FAILED);
        assertThat(savedBooking.findOccurrence(occurrenceId).getStatus()).isEqualTo(OccurrenceStatus.CREATED);
        assertThat(savedBooking.getStatus()).isEqualTo(BookingStatus.PENDING_PAYMENT);
    }

    @Test
    void shouldRejectPayingCancelledOrAlreadyConfirmedOccurrence() {
        Booking cancelledBooking = createScheduledBooking();
        String cancelledOccurrenceId = cancelledBooking.getOccurrences().getFirst().getId();
        cancelledBooking.cancelOccurrence(cancelledOccurrenceId);
        bookingRepository.save(cancelledBooking);

        assertThatThrownBy(() -> paymentService.pay(
                cancelledBooking.getId(), cancelledOccurrenceId, PaymentMethodType.UPI, validUpiDetails(), "idem-cancelled"
        )).isInstanceOf(InvalidStateTransitionException.class);

        Booking confirmedBooking = bookingService.create(scheduledCommand(
                maid.getId(), ServiceType.CLEANING, MONDAY.atTime(14, 0), Duration.ofHours(1)
        ));
        String confirmedOccurrenceId = confirmedBooking.getOccurrences().getFirst().getId();
        paymentService.pay(
                confirmedBooking.getId(), confirmedOccurrenceId, PaymentMethodType.UPI, validUpiDetails(), "idem-first"
        );

        assertThatThrownBy(() -> paymentService.pay(
                confirmedBooking.getId(), confirmedOccurrenceId, PaymentMethodType.UPI, validUpiDetails(), "idem-second"
        )).isInstanceOf(InvalidStateTransitionException.class);
        assertThat(paymentGateway.getChargeCalls()).isEqualTo(1);
    }

    @Test
    void shouldKeepRecurringBookingPendingUntilAllOccurrencesArePaid() {
        Booking booking = bookingService.create(recurringCommand(
                maid.getId(),
                ServiceType.CLEANING,
                new RecurrenceRule(
                        Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY),
                        LocalTime.of(16, 0),
                        Duration.ofHours(1),
                        MONDAY,
                        MONDAY.plusDays(1)
                )
        ));
        String firstId = booking.getOccurrences().get(0).getId();
        String secondId = booking.getOccurrences().get(1).getId();

        paymentService.pay(booking.getId(), firstId, PaymentMethodType.UPI, validUpiDetails(), "idem-rec-1");
        assertThat(bookingRepository.findById(booking.getId()).orElseThrow().getStatus())
                .isEqualTo(BookingStatus.PENDING_PAYMENT);

        paymentService.pay(booking.getId(), secondId, PaymentMethodType.UPI, validUpiDetails(), "idem-rec-2");
        assertThat(bookingRepository.findById(booking.getId()).orElseThrow().getStatus())
                .isEqualTo(BookingStatus.CONFIRMED);
    }

    @Test
    void shouldRejectMissingOrBlankIdempotencyKey() {
        Booking booking = createScheduledBooking();
        String occurrenceId = booking.getOccurrences().getFirst().getId();

        assertThatThrownBy(() -> paymentService.pay(
                booking.getId(), occurrenceId, PaymentMethodType.UPI, validUpiDetails(), null
        )).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> paymentService.pay(
                booking.getId(), occurrenceId, PaymentMethodType.UPI, validUpiDetails(), "   "
        )).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowResourceNotFoundForUnknownBooking() {
        assertThatThrownBy(() -> paymentService.pay(
                "missing-booking", "occ-1", PaymentMethodType.UPI, validUpiDetails(), "idem-missing"
        )).isInstanceOf(ResourceNotFoundException.class);
    }
}
