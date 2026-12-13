package com.rupeek.maidbooking_interview.dto.response;

import com.rupeek.maidbooking_interview.domain.booking.OccurrenceStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@AllArgsConstructor
public class OccurrenceResponse {
    @Getter
    @Setter
    private String id;
    @Getter
    @Setter
    private LocalDateTime start;
    @Getter
    @Setter
    private LocalDateTime end;
    @Getter
    @Setter
    private OccurrenceStatus status;
    @Getter
    @Setter
    private BigDecimal price;
    @Getter
    @Setter
    private String paymentId;
}
