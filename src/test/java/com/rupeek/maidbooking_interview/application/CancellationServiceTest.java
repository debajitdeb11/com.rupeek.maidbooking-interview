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
import com.rupeek.maidbooking_interview.domain.cancellation.CancellationResult;
import com.rupeek.maidbooking_interview.domain.cancellation.TimeBasedCancellationPolicy;
import com.rupeek.maidbooking_interview.domain.common.InvalidStateTransitionException;
import com.rupeek.maidbooking_interview.domain.common.Money;
import com.rupeek.maidbooking_interview.domain.common.ResourceNotFoundException;
import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import com.rupeek.maidbooking_interview.domain.maid.Maid;
import com.rupeek.maidbooking_interview.domain.maid.MaidRepository;
import com.rupeek.maidbooking_interview.domain.payment.Payment;
import com.rupeek.maidbooking_interview.domain.payment.PaymentMethodRegistry;
import com.rupeek.maidbooking_interview.domain.payment.PaymentMethodType;
import com.rupeek.maidbooking_interview.domain.payment.PaymentRepository;
import com.rupeek.maidbooking_interview.domain.payment.PaymentStatus;
import com.rupeek.maidbooking_interview.domain.payment.UpiPaymentHandler;
import com.rupeek.maidbooking_interview.domain.pricing.FlatHourlyPricingStrategy;
import com.rupeek.maidbooking_interview.domain.pricing.PricingStrategy;
import com.rupeek.maidbooking_interview.fixtures.CountingPaymentGateway;
import com.rupeek.maidbooking_interview.infrastructure.persistence.InMemoryBookingRepository;
import com.rupeek.maidbooking_interview.infrastructure.persistence.InMemoryMaidRepository;
import com.rupeek.maidbooking_interview.infrastructure.persistence.InMemoryPaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.FIXED_CLOCK;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.INR;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.MONDAY;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.ZONE;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.defaultMaid;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.inr;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.recurringCommand;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.scheduledCommand;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.validUpiDetails;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CancellationServiceTest {

    private BookingRepository bookingRepository;
    private PaymentRepository paymentRepository;
    private AvailabilityService availabilityService;
    private CountingPaymentGateway paymentGateway;
    private MaidLockManager lockManager;
    private BookingService bookingService;
    private PaymentService paymentService;
    private CancellationService cancellationService;
    private Maid maid;

    @BeforeEach
    void setUp() {
        MaidRepository maidRepository = new InMemoryMaidRepository();
        bookingRepository = new InMemoryBookingRepository();
        paymentRepository = new InMemoryPaymentRepository();
        availabilityService = new AvailabilityService(bookingRepository);
        paymentGateway = new CountingPaymentGateway();
        lockManager = new MaidLockManager();

        PricingStrategy pricingStrategy = new FlatHourlyPricingStrategy();
        BookingStrategyRegistry bookingRegistry = new BookingStrategyRegistry(List.of(
                new ScheduledBookingStrategy(FIXED_CLOCK, pricingStrategy),
                new RecurringBookingStrategy(pricingStrategy)
        ));
        bookingService = new BookingService(
                maidRepository, bookingRepository, bookingRegistry, availabilityService, lockManager
        );
        paymentService = new PaymentService(
                bookingRepository,
                paymentRepository,
                new PaymentMethodRegistry(List.of(new UpiPaymentHandler())),
                paymentGateway,
                lockManager
        );
        cancellationService = cancellationServiceAt(FIXED_CLOCK);
        maid = maidRepository.save(defaultMaid());
    }

    private CancellationService cancellationServiceAt(Clock clock) {
        return new CancellationService(
                bookingRepository,
                paymentRepository,
                new TimeBasedCancellationPolicy(ZONE),
                paymentGateway,
                lockManager,
                clock
        );
    }

    private Booking createThreeDayRecurringBooking() {
        RecurrenceRule rule = new RecurrenceRule(
                Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY),
                LocalTime.of(9, 0),
                Duration.ofHours(1),
                MONDAY,
                MONDAY.plusDays(2)
        );
        return bookingService.create(recurringCommand(maid.getId(), ServiceType.CLEANING, rule));
    }

    @Test
    void shouldCancelSingleOccurrenceOfRecurringBookingLeaveOthersActiveAndFreeSlot() {
        Booking booking = createThreeDayRecurringBooking();
        BookingOccurrence mon = booking.getOccurrences().get(0);
        BookingOccurrence tue = booking.getOccurrences().get(1);
        BookingOccurrence wed = booking.getOccurrences().get(2);

        CancellationResult result = cancellationService.cancelOccurrence(booking.getId(), tue.getId());

        Booking updated = bookingRepository.findById(booking.getId()).orElseThrow();
        assertThat(result.getOccurrenceId()).isEqualTo(tue.getId());
        assertThat(result.getRefundAmount()).isEqualTo(Money.zero(INR));
        assertThat(updated.getStatus()).isEqualTo(BookingStatus.PARTIALLY_CANCELLED);
        assertThat(updated.findOccurrence(tue.getId()).getStatus()).isEqualTo(OccurrenceStatus.CANCELLED);
        assertThat(updated.findOccurrence(mon.getId()).getStatus()).isEqualTo(OccurrenceStatus.CREATED);
        assertThat(updated.findOccurrence(wed.getId()).getStatus()).isEqualTo(OccurrenceStatus.CREATED);

        assertThat(availabilityService.isAvailable(maid, tue.getSlot())).isTrue();
        assertThat(availabilityService.isAvailable(maid, mon.getSlot())).isFalse();
        assertThat(availabilityService.isAvailable(maid, wed.getSlot())).isFalse();
    }

    @Test
    void shouldCancelWholeSeriesAndRefundPaidOccurrencesPerPolicy() {
        Booking booking = createThreeDayRecurringBooking();
        BookingOccurrence mon = booking.getOccurrences().get(0); // +1h -> 0% refund
        BookingOccurrence tue = booking.getOccurrences().get(1); // +25h -> 100% refund
        BookingOccurrence wed = booking.getOccurrences().get(2); // unpaid -> 0 refund

        Payment monPayment = paymentService.pay(booking.getId(), mon.getId(), PaymentMethodType.UPI, validUpiDetails(), "k-mon");
        Payment tuePayment = paymentService.pay(booking.getId(), tue.getId(), PaymentMethodType.UPI, validUpiDetails(), "k-tue");

        List<CancellationResult> results = cancellationService.cancelBooking(booking.getId());

        Booking updated = bookingRepository.findById(booking.getId()).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(BookingStatus.CANCELLED);
        assertThat(results).hasSize(3);
        assertThat(results.get(0).getRefundAmount()).isEqualTo(Money.zero(INR));
        assertThat(results.get(1).getRefundAmount()).isEqualTo(inr("200.00"));
        assertThat(results.get(2).getRefundAmount()).isEqualTo(Money.zero(INR));

        assertThat(paymentRepository.findById(monPayment.getId()).orElseThrow().getStatus()).isEqualTo(PaymentStatus.SUCCESS);
        assertThat(paymentRepository.findById(tuePayment.getId()).orElseThrow().getStatus()).isEqualTo(PaymentStatus.REFUNDED);
        assertThat(paymentGateway.getRefundCalls()).isEqualTo(1);
        assertThat(availabilityService.isAvailable(maid, mon.getSlot())).isTrue();
        assertThat(availabilityService.isAvailable(maid, tue.getSlot())).isTrue();
        assertThat(availabilityService.isAvailable(maid, wed.getSlot())).isTrue();
    }

    @Test
    void shouldApplyPartialRefundPerPolicyOnPaidOccurrence() {
        Booking booking = bookingService.create(scheduledCommand(
                maid.getId(), ServiceType.CLEANING, MONDAY.plusDays(1).atTime(9, 0), Duration.ofHours(1)
        ));
        String occurrenceId = booking.getOccurrences().getFirst().getId();
        Payment payment = paymentService.pay(booking.getId(), occurrenceId, PaymentMethodType.UPI, validUpiDetails(), "k-70");

        // Cancel 15 hours before start (Monday 18:00 for Tuesday 09:00) -> 70% of 200.00 = 140.00
        Clock fifteenHoursBefore = Clock.fixed(MONDAY.atTime(18, 0).atZone(ZONE).toInstant(), ZONE);
        CancellationResult result = cancellationServiceAt(fifteenHoursBefore).cancelOccurrence(booking.getId(), occurrenceId);

        Payment updatedPayment = paymentRepository.findById(payment.getId()).orElseThrow();
        assertThat(result.getRefundAmount()).isEqualTo(inr("140.00"));
        assertThat(updatedPayment.getStatus()).isEqualTo(PaymentStatus.PARTIALLY_REFUNDED);
        assertThat(updatedPayment.getRefundedAmount()).isEqualTo(inr("140.00"));
        assertThat(paymentGateway.getRefundCalls()).isEqualTo(1);
    }

    @Test
    void shouldRefundZeroForUnpaidOccurrenceWithoutCallingGateway() {
        Booking booking = bookingService.create(scheduledCommand(
                maid.getId(), ServiceType.CLEANING, MONDAY.plusDays(1).atTime(9, 0), Duration.ofHours(1)
        ));
        String occurrenceId = booking.getOccurrences().getFirst().getId();

        CancellationResult result = cancellationService.cancelOccurrence(booking.getId(), occurrenceId);

        assertThat(result.getRefundAmount()).isEqualTo(Money.zero(INR));
        assertThat(paymentGateway.getRefundCalls()).isZero();
    }

    @Test
    void shouldRejectCancellingOccurrenceOrWholeBookingTwice() {
        Booking booking = createThreeDayRecurringBooking();
        String firstId = booking.getOccurrences().getFirst().getId();

        cancellationService.cancelOccurrence(booking.getId(), firstId);
        assertThatThrownBy(() -> cancellationService.cancelOccurrence(booking.getId(), firstId))
                .isInstanceOf(InvalidStateTransitionException.class);

        cancellationService.cancelBooking(booking.getId());
        assertThatThrownBy(() -> cancellationService.cancelBooking(booking.getId()))
                .isInstanceOf(InvalidStateTransitionException.class);
    }

    @Test
    void shouldThrowResourceNotFoundForUnknownBooking() {
        assertThatThrownBy(() -> cancellationService.cancelBooking("unknown"))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> cancellationService.cancelOccurrence("unknown", "occ-1"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
