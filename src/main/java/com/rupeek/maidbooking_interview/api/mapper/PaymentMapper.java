package com.rupeek.maidbooking_interview.api.mapper;

import com.rupeek.maidbooking_interview.domain.payment.Payment;
import com.rupeek.maidbooking_interview.dto.response.PaymentResponse;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    public PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getOccurrenceId(),
                payment.getStatus(),
                payment.getAmount().getAmount(),
                payment.getMethod());
    }
}
