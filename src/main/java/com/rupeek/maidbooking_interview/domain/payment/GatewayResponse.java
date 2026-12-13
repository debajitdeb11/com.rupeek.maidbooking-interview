package com.rupeek.maidbooking_interview.domain.payment;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public class GatewayResponse {
    @Getter
    private final boolean success;
    @Getter
    private final String referenceId;
    @Getter
    private final String failureReason;

    public static GatewayResponse success(String referenceId) {
        return new GatewayResponse(true, referenceId, null);
    }

    public static GatewayResponse failure(String failureReason) {
        return new GatewayResponse(false, null, failureReason);
    }
}
