package com.rupeek.maidbooking_interview.domain.payment;

import com.rupeek.maidbooking_interview.domain.common.Money;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;

@AllArgsConstructor
public class GatewayChargeRequest {
    @Getter
    private final Money amount;
    @Getter
    private final PaymentMethodType method;
    @Getter
    private final Map<String, String> details;
}
