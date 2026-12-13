package com.rupeek.maidbooking_interview.dto.response;

import com.rupeek.maidbooking_interview.domain.payment.PaymentMethodType;
import com.rupeek.maidbooking_interview.domain.payment.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@AllArgsConstructor
public class PaymentResponse {
    @Getter
    @Setter
    private String paymentId;
    @Getter
    @Setter
    private String occurrenceId;
    @Getter
    @Setter
    private PaymentStatus status;
    @Getter
    @Setter
    private BigDecimal amount;
    @Getter
    @Setter
    private PaymentMethodType method;
}
