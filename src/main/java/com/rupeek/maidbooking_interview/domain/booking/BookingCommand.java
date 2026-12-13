package com.rupeek.maidbooking_interview.domain.booking;

import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import lombok.Getter;
import lombok.Setter;

import java.time.Duration;
import java.time.LocalDateTime;

public class BookingCommand {
    @Getter
    @Setter
    private BookingType bookingType;
    @Getter
    @Setter
    private String customerId;
    @Getter
    @Setter
    private String maidId;
    @Getter
    @Setter
    private ServiceType serviceType;
    @Getter
    @Setter
    private LocalDateTime start;
    @Getter
    @Setter
    private Duration duration;
    @Getter
    @Setter
    private RecurrenceRule recurrenceRule;
}
