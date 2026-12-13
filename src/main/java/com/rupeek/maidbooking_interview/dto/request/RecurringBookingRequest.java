package com.rupeek.maidbooking_interview.dto.request;

import com.rupeek.maidbooking_interview.domain.booking.BookingCommand;
import com.rupeek.maidbooking_interview.domain.booking.BookingType;
import com.rupeek.maidbooking_interview.domain.booking.RecurrenceRule;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

public final class RecurringBookingRequest extends BaseBookingRequest implements CreateBookingRequest {
    @NotNull
    @Getter
    @Setter
    private LocalTime startTime;
    @NotEmpty
    @Getter
    @Setter
    private Set<DayOfWeek> days;
    @NotNull
    @Getter
    @Setter
    private LocalDate startDate;
    @NotNull
    @Getter
    @Setter
    private LocalDate endDate;

    @Override
    public BookingCommand toCommand() {
        BookingCommand command = baseCommand(BookingType.RECURRING);
        command.setRecurrenceRule(new RecurrenceRule(days, startTime, Duration.ofMinutes(getDurationMinutes()), startDate, endDate));

        return command;
    }
}
