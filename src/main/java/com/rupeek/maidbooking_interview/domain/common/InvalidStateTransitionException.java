package com.rupeek.maidbooking_interview.domain.common;

public class InvalidStateTransitionException extends DomainException {
    public InvalidStateTransitionException(String entity, Object from, Object to) {
        super("Cannot move " + entity + " from " + from + " to " + to);
    }
}
