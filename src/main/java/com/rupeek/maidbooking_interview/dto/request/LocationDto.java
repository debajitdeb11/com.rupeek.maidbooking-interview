package com.rupeek.maidbooking_interview.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
public class LocationDto {
    @NotBlank
    @Getter
    @Setter
    private String city;
    @NotBlank
    @Getter
    @Setter
    private String locality;
    @NotBlank
    @Getter
    @Setter
    private String pincode;
}
