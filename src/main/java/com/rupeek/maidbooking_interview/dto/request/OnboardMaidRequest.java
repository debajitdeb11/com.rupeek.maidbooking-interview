package com.rupeek.maidbooking_interview.dto.request;

import com.rupeek.maidbooking_interview.domain.common.Gender;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

public class OnboardMaidRequest {
    @NotBlank
    @Getter
    @Setter
    private String name;
    @NotNull
    @Getter
    @Setter
    private Gender gender;
    @Valid
    @NotNull
    @Getter
    @Setter
    private LocationDto location;
    @NotEmpty
    @Getter
    @Setter
    private List<@Valid ServiceOfferingDto> services;
    @NotEmpty
    @Setter
    @Getter
    private List<@Valid AvailabilityWindowDto> availability;
}
