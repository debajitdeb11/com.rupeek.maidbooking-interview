package com.rupeek.maidbooking_interview.domain.common;

public abstract class DomainException extends RuntimeException {
    protected DomainException(String message) {
        super(message);
    }
}
