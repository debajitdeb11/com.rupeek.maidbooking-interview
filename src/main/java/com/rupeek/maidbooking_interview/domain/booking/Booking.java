package com.rupeek.maidbooking_interview.domain.booking;

import com.rupeek.maidbooking_interview.domain.common.InvalidStateTransitionException;
import com.rupeek.maidbooking_interview.domain.common.ResourceNotFoundException;
import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import com.rupeek.maidbooking_interview.domain.common.TimeSlot;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public abstract class Booking {
    @Getter
    private final String id;
    @Getter
    private final String customerId;
    @Getter
    private final String maidId;
    @Getter
    private final ServiceType serviceType;
    @Getter
    private BookingStatus status;
    @Getter
    private final Instant createdAt;
    private final List<BookingOccurrence> occurrences;

    protected Booking(String customerId, String maidId, ServiceType serviceType, List<BookingOccurrence> occurrences) {
        if (occurrences == null || occurrences.isEmpty()) {
            throw new IllegalArgumentException("A booking needs at least one occurrence");
        }
        this.id = UUID.randomUUID().toString();
        this.customerId = customerId;
        this.maidId = maidId;
        this.serviceType = serviceType;
        this.createdAt = Instant.now();
        this.status = BookingStatus.PENDING_PAYMENT;
        this.occurrences = new ArrayList<>(occurrences);
    }

    public abstract BookingType type();

    public List<BookingOccurrence> getOccurrences() {
        return Collections.unmodifiableList(occurrences);
    }

    public BookingOccurrence findOccurrence(String occurrenceId) {
        return occurrences.stream()
                .filter(occurrence -> occurrence.getId().equals(occurrenceId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Occurrence", occurrenceId));
    }

    public void confirmOccurrence(String occurrenceId, String paymentId) {
        findOccurrence(occurrenceId).confirm(paymentId);
        refreshStatus();
    }

    public BookingOccurrence cancelOccurrence(String occurrenceId) {
        BookingOccurrence occurrence = findOccurrence(occurrenceId);
        occurrence.cancel();
        refreshStatus();
        return occurrence;
    }

    // Cancels every occurrence that is still active and returns them (e.g. for refunds)
    public List<BookingOccurrence> cancelAll() {
        List<BookingOccurrence> active = occurrences.stream().filter(BookingOccurrence::blocksSlot).toList();
        if (active.isEmpty()) {
            throw new InvalidStateTransitionException("Booking", status, BookingStatus.CANCELLED);
        }
        active.forEach(BookingOccurrence::cancel);
        refreshStatus();
        return active;
    }

    public List<TimeSlot> activeSlots() {
        return occurrences.stream()
                .filter(BookingOccurrence::blocksSlot)
                .map(BookingOccurrence::getSlot)
                .toList();
    }

    // Booking status is always derived from its occurrences, never set from outside
    private void refreshStatus() {
        List<BookingOccurrence> live = occurrences.stream()
                .filter(occurrence -> occurrence.getStatus() != OccurrenceStatus.CANCELLED)
                .toList();

        if (live.isEmpty()) {
            status = BookingStatus.CANCELLED;
        } else if (live.size() < occurrences.size()) {
            status = BookingStatus.PARTIALLY_CANCELLED;
        } else if (live.stream().allMatch(occurrence -> occurrence.getStatus() == OccurrenceStatus.COMPLETED)) {
            status = BookingStatus.COMPLETED;
        } else if (live.stream().noneMatch(occurrence -> occurrence.getStatus() == OccurrenceStatus.CREATED)) {
            status = BookingStatus.CONFIRMED;
        } else {
            status = BookingStatus.PENDING_PAYMENT;
        }
    }
}
