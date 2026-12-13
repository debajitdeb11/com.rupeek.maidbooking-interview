package com.rupeek.maidbooking_interview.application;

import com.rupeek.maidbooking_interview.domain.booking.Booking;
import com.rupeek.maidbooking_interview.domain.booking.BookingOccurrence;
import com.rupeek.maidbooking_interview.domain.booking.BookingRepository;
import com.rupeek.maidbooking_interview.domain.cancellation.CancellationPolicy;
import com.rupeek.maidbooking_interview.domain.cancellation.CancellationResult;
import com.rupeek.maidbooking_interview.domain.common.Money;
import com.rupeek.maidbooking_interview.domain.common.ResourceNotFoundException;
import com.rupeek.maidbooking_interview.domain.payment.Payment;
import com.rupeek.maidbooking_interview.domain.payment.PaymentGateway;
import com.rupeek.maidbooking_interview.domain.payment.PaymentRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.Currency;
import java.util.List;

@Service
@AllArgsConstructor
public class CancellationService {
    private static final Currency DEFAULT_CURRENCY = Currency.getInstance("INR");

    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final CancellationPolicy cancellationPolicy;
    private final PaymentGateway paymentGateway;
    private final MaidLockManager lockManager;
    private final Clock clock;

    public List<CancellationResult> cancelBooking(String bookingId) {
        Booking booking = findBooking(bookingId);

        return lockManager.withLock(booking.getMaidId(), () -> {
            List<BookingOccurrence> cancelled = booking.cancelAll();
            bookingRepository.save(booking);
            return cancelled.stream().map(this::refund).toList();
        });
    }

    public CancellationResult cancelOccurrence(String bookingId, String occurrenceId) {
        Booking booking = findBooking(bookingId);

        return lockManager.withLock(booking.getMaidId(), () -> {
            BookingOccurrence cancelled = booking.cancelOccurrence(occurrenceId);
            bookingRepository.save(booking);
            return refund(cancelled);
        });
    }

    // Unpaid occurrences have nothing to refund; the policy decides the amount for paid ones
    private CancellationResult refund(BookingOccurrence occurrence) {
        if (occurrence.getPaymentId() == null) {
            return new CancellationResult(occurrence.getId(), Money.zero(DEFAULT_CURRENCY));
        }
        Payment payment = paymentRepository.findById(occurrence.getPaymentId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment", occurrence.getPaymentId()));
        Money refundAmount = cancellationPolicy.refundAmount(occurrence, payment, Instant.now(clock));
        if (!refundAmount.isZero()) {
            paymentGateway.refund(payment.getGatewayReference(), refundAmount);
            payment.refund(refundAmount);
            paymentRepository.save(payment);
        }

        return new CancellationResult(occurrence.getId(), refundAmount);
    }

    private Booking findBooking(String bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", bookingId));
    }
}
