package com.rupeek.maidbooking_interview.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@AllArgsConstructor
public class CancellationResponse {
    @Getter
    @Setter
    private List<CancelledOccurrenceDto> cancelled;
    @Getter
    @Setter
    private BigDecimal totalRefund;
}
