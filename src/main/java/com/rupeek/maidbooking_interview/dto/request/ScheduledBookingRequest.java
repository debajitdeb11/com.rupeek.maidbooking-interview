package com.rupeek.maidbooking_interview.dto.request;

import com.rupeek.maidbooking_interview.domain.booking.BookingCommand;
import com.rupeek.maidbooking_interview.domain.booking.BookingType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

public final class ScheduledBookingRequest extends BaseBookingRequest implements CreateBookingRequest {
    @NotNull
    @Future
    @Getter
    @Setter
    private LocalDateTime start;

    @Override
    public BookingCommand toCommand() {
        BookingCommand command = baseCommand(BookingType.SCHEDULED);
        command.setStart(start);

        return command;
    }
}
