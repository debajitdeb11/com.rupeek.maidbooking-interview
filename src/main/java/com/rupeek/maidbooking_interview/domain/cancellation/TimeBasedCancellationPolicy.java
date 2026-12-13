package com.rupeek.maidbooking_interview.domain.cancellation;

import com.rupeek.maidbooking_interview.domain.booking.BookingOccurrence;
import com.rupeek.maidbooking_interview.domain.common.Money;
import com.rupeek.maidbooking_interview.domain.payment.Payment;
import lombok.AllArgsConstructor;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

@AllArgsConstructor
public class TimeBasedCancellationPolicy implements CancellationPolicy {
    private final ZoneId zone;

    @Override
    public Money refundAmount(BookingOccurrence bookingOccurrence, Payment payment, Instant cancelledAt) {
        // >= 24 hrs before start = 100% refund
        // >= 12 hrs before start = 70% refund
        // >= 2 hrs before start  = 30% refund
        // otherwise              = no refund
        Instant slotStart = bookingOccurrence.getSlot().getStartTime().atZone(zone).toInstant();
        long hoursBeforeStart = Duration.between(cancelledAt, slotStart).toHours();

        return payment.getAmount().percentage(refundPercent(hoursBeforeStart));
    }

    private int refundPercent(long hoursBeforeStart) {
        if (hoursBeforeStart >= 24) {
            return 100;
        }
        if (hoursBeforeStart >= 12) {
            return 70;
        }
        if (hoursBeforeStart >= 2) {
            return 30;
        }
        return 0;
    }
}
