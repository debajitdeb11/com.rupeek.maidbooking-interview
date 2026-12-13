package com.rupeek.maidbooking_interview.domain.cancellation;

import com.rupeek.maidbooking_interview.domain.common.Money;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public class CancellationResult {
    @Getter
    private final String occurrenceId;
    @Getter
    private final Money refundAmount;
}
