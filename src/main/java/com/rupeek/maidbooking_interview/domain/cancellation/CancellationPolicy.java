package com.rupeek.maidbooking_interview.domain.cancellation;

import com.rupeek.maidbooking_interview.domain.booking.BookingOccurrence;
import com.rupeek.maidbooking_interview.domain.common.Money;
import com.rupeek.maidbooking_interview.domain.payment.Payment;

import java.time.Instant;

public interface CancellationPolicy {
    Money refundAmount(BookingOccurrence bookingOccurrence, Payment payment, Instant cancelledAt);
}
