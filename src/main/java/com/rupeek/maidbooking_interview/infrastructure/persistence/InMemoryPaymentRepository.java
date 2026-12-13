package com.rupeek.maidbooking_interview.infrastructure.persistence;

import com.rupeek.maidbooking_interview.domain.payment.Payment;
import com.rupeek.maidbooking_interview.domain.payment.PaymentRepository;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryPaymentRepository implements PaymentRepository {
    private final Map<String, Payment> paymentsById = new ConcurrentHashMap<>();
    private final Map<String, Payment> paymentsByIdempotencyKey = new ConcurrentHashMap<>();

    @Override
    public Payment save(Payment payment) {
        paymentsById.put(payment.getId(), payment);
        paymentsByIdempotencyKey.put(payment.getIdempotencyKey(), payment);
        return payment;
    }

    @Override
    public Optional<Payment> findById(String id) {
        return Optional.ofNullable(paymentsById.get(id));
    }

    @Override
    public Optional<Payment> findByIdempotencyKey(String key) {
        return Optional.ofNullable(paymentsByIdempotencyKey.get(key));
    }
}
