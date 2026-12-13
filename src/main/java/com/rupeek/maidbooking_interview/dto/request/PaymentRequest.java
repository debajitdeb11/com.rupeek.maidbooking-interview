package com.rupeek.maidbooking_interview.dto.request;

import com.rupeek.maidbooking_interview.domain.payment.PaymentMethodType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

public class PaymentRequest {
    @NotNull
    @Getter
    @Setter
    private PaymentMethodType method;
    @Getter
    @Setter
    private Map<String, String> details;
}
