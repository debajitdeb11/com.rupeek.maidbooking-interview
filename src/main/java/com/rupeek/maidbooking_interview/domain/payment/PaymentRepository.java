package com.rupeek.maidbooking_interview.domain.payment;

import java.util.Optional;

public interface PaymentRepository {
    Payment save(Payment payment);
    Optional<Payment> findById(String id);
    Optional<Payment> findByIdempotencyKey(String key);
}
