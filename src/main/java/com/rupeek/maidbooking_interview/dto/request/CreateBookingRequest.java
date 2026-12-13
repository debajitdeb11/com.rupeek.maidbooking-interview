package com.rupeek.maidbooking_interview.dto.request;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.rupeek.maidbooking_interview.domain.booking.BookingCommand;
import com.rupeek.maidbooking_interview.domain.common.ServiceType;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = InstantBookingRequest.class, name = "INSTANT"),
        @JsonSubTypes.Type(value = ScheduledBookingRequest.class, name = "SCHEDULED"),
        @JsonSubTypes.Type(value = RecurringBookingRequest.class, name = "RECURRING")
})
public sealed interface CreateBookingRequest permits InstantBookingRequest, ScheduledBookingRequest, RecurringBookingRequest {
    String getCustomerId();
    String getMaidId();
    ServiceType getServiceType();

    BookingCommand toCommand();
}
