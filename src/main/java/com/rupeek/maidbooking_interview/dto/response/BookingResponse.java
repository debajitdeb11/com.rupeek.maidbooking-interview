package com.rupeek.maidbooking_interview.dto.response;

import com.rupeek.maidbooking_interview.domain.booking.BookingStatus;
import com.rupeek.maidbooking_interview.domain.booking.BookingType;
import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@AllArgsConstructor
public class BookingResponse {
    @Getter
    @Setter
    private String id;
    @Getter
    @Setter
    private BookingType type;
    @Getter
    @Setter
    private BookingStatus status;
    @Getter
    @Setter
    private String maidId;
    @Getter
    @Setter
    private String customerId;
    @Getter
    @Setter
    private ServiceType serviceType;
    @Getter
    @Setter
    private List<OccurrenceResponse> occurrences;
    @Getter
    @Setter
    private BigDecimal totalPrice;
}
