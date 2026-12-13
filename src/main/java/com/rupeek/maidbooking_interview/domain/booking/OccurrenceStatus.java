package com.rupeek.maidbooking_interview.domain.booking;

public enum OccurrenceStatus {
    CREATED,
    CONFIRMED,
    CANCELLED,
    COMPLETED;

    public boolean canMoveTo(OccurrenceStatus next) {
        return switch (this) {
            case CREATED -> next == CONFIRMED || next == CANCELLED;
            case CONFIRMED -> next == COMPLETED || next == CANCELLED;
            case CANCELLED, COMPLETED -> false;
        };
    }
}
