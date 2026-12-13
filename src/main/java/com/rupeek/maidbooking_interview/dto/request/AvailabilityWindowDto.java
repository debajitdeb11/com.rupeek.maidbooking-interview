package com.rupeek.maidbooking_interview.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.DayOfWeek;
import java.time.LocalTime;

@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityWindowDto {
    @NotNull
    @Getter
    @Setter
    private DayOfWeek day;
    @NotNull
    @Getter
    @Setter
    private LocalTime from;
    @NotNull
    @Getter
    @Setter
    private LocalTime to;
}
