package com.rupeek.maidbooking_interview.application;

import com.rupeek.maidbooking_interview.domain.booking.Booking;
import com.rupeek.maidbooking_interview.domain.booking.BookingOccurrence;
import com.rupeek.maidbooking_interview.domain.booking.BookingRepository;
import com.rupeek.maidbooking_interview.domain.booking.OccurrenceStatus;
import com.rupeek.maidbooking_interview.domain.common.InvalidStateTransitionException;
import com.rupeek.maidbooking_interview.domain.common.PaymentFailedException;
import com.rupeek.maidbooking_interview.domain.payment.GatewayResponse;
import com.rupeek.maidbooking_interview.domain.payment.Payment;
import com.rupeek.maidbooking_interview.domain.payment.PaymentGateway;
import com.rupeek.maidbooking_interview.domain.payment.PaymentMethodHandler;
import com.rupeek.maidbooking_interview.domain.payment.PaymentMethodRegistry;
import com.rupeek.maidbooking_interview.domain.payment.PaymentMethodType;
import com.rupeek.maidbooking_interview.domain.payment.PaymentRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
@AllArgsConstructor
public class PaymentService {
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentMethodRegistry methodRegistry;
    private final PaymentGateway paymentGateway;
    private final MaidLockManager lockManager;

    public Payment pay(String bookingId, String occurrenceId, PaymentMethodType method,
                       Map<String, String> details, String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("An idempotency key is required");
        }
        Booking booking = findBooking(bookingId);

        // Same lock as booking, so paying and cancelling the same occurrence cannot interleave
        return lockManager.withLock(booking.getMaidId(), () -> {
            Optional<Payment> existing = paymentRepository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                return replay(existing.get(), occurrenceId);
            }
            return charge(booking, occurrenceId, method, details, idempotencyKey);
        });
    }

    // A repeated request returns the original payment instead of charging again
    private Payment replay(Payment existing, String occurrenceId) {
        if (!existing.getOccurrenceId().equals(occurrenceId)) {
            throw new IllegalArgumentException("Idempotency key was already used for a different occurrence");
        }
        return existing;
    }

    private Payment charge(Booking booking, String occurrenceId, PaymentMethodType method,
                           Map<String, String> details, String idempotencyKey) {
        BookingOccurrence occurrence = booking.findOccurrence(occurrenceId);
        if (occurrence.getStatus() != OccurrenceStatus.CREATED) {
            throw new InvalidStateTransitionException("Occurrence", occurrence.getStatus(), OccurrenceStatus.CONFIRMED);
        }
        PaymentMethodHandler handler = methodRegistry.forType(method);
        handler.validate(details);

        Payment payment = paymentRepository.save(new Payment(occurrenceId, occurrence.getPrice(), method, idempotencyKey));
        GatewayResponse response = paymentGateway.charge(handler.toChargeRequest(occurrence.getPrice(), details));
        if (!response.isSuccess()) {
            payment.markFailed();
            paymentRepository.save(payment);
            throw new PaymentFailedException(response.getFailureReason());
        }
        payment.markSuccess(response.getReferenceId());
        booking.confirmOccurrence(occurrenceId, payment.getId());
        bookingRepository.save(booking);

        return paymentRepository.save(payment);
    }

    private Booking findBooking(String bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new com.rupeek.maidbooking_interview.domain.common.ResourceNotFoundException("Booking", bookingId));
    }
}
