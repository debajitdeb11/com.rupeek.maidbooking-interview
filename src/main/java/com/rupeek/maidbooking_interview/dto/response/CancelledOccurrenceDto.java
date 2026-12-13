package com.rupeek.maidbooking_interview.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@AllArgsConstructor
public class CancelledOccurrenceDto {
    @Getter
    @Setter
    private String occurrenceId;
    @Getter
    @Setter
    private BigDecimal refundAmount;
}
