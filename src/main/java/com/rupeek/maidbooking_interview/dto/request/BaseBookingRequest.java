package com.rupeek.maidbooking_interview.dto.request;

import com.rupeek.maidbooking_interview.domain.booking.BookingCommand;
import com.rupeek.maidbooking_interview.domain.booking.BookingType;
import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.time.Duration;

// Fields shared by every booking request type
public abstract class BaseBookingRequest {
    @NotBlank
    @Getter
    @Setter
    private String customerId;
    @NotBlank
    @Getter
    @Setter
    private String maidId;
    @NotNull
    @Getter
    @Setter
    private ServiceType serviceType;
    @Positive
    @Max(480)
    @Getter
    @Setter
    private int durationMinutes;

    protected BookingCommand baseCommand(BookingType bookingType) {
        BookingCommand command = new BookingCommand();
        command.setBookingType(bookingType);
        command.setCustomerId(customerId);
        command.setMaidId(maidId);
        command.setServiceType(serviceType);
        command.setDuration(Duration.ofMinutes(durationMinutes));

        return command;
    }
}
