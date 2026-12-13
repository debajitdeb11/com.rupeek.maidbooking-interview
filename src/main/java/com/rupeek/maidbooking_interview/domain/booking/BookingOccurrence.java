package com.rupeek.maidbooking_interview.domain.booking;

import com.rupeek.maidbooking_interview.domain.common.InvalidStateTransitionException;
import com.rupeek.maidbooking_interview.domain.common.Money;
import com.rupeek.maidbooking_interview.domain.common.TimeSlot;
import lombok.Getter;

import java.util.UUID;

public class BookingOccurrence {
    @Getter
    private final String id;
    @Getter
    private final TimeSlot slot;
    @Getter
    private final Money price;
    @Getter
    private OccurrenceStatus status;
    @Getter
    private String paymentId;

    public BookingOccurrence(TimeSlot slot, Money price) {
        this.id = UUID.randomUUID().toString();
        this.slot = slot;
        this.price = price;
        this.status = OccurrenceStatus.CREATED;
    }

    public void confirm(String paymentId) {
        moveTo(OccurrenceStatus.CONFIRMED);
        this.paymentId = paymentId;
    }

    public void cancel() {
        moveTo(OccurrenceStatus.CANCELLED);
    }

    public void complete() {
        moveTo(OccurrenceStatus.COMPLETED);
    }

    // Unpaid (CREATED) and paid (CONFIRMED) occurrences both hold the maid's slot
    public boolean blocksSlot() {
        return status == OccurrenceStatus.CREATED || status == OccurrenceStatus.CONFIRMED;
    }

    private void moveTo(OccurrenceStatus next) {
        if (!status.canMoveTo(next)) {
            throw new InvalidStateTransitionException("Occurrence", status, next);
        }
        this.status = next;
    }
}
