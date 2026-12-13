package com.rupeek.maidbooking_interview.domain.payment;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class PaymentMethodRegistry {
    private final Map<PaymentMethodType, PaymentMethodHandler> map;

    public PaymentMethodRegistry(List<PaymentMethodHandler> handlers) {
        this.map = handlers.stream().collect(Collectors.toMap(PaymentMethodHandler::supports, Function.identity()));
    }

    public PaymentMethodHandler forType(PaymentMethodType method) {
        if (!map.containsKey(method)) {
            throw new IllegalArgumentException("Unsupported payment method: " + method);
        }

        return map.get(method);
    }
}
