package com.rupeek.maidbooking_interview.dto.response;

import com.rupeek.maidbooking_interview.domain.common.Gender;
import com.rupeek.maidbooking_interview.dto.request.AvailabilityWindowDto;
import com.rupeek.maidbooking_interview.dto.request.LocationDto;
import com.rupeek.maidbooking_interview.dto.request.ServiceOfferingDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@AllArgsConstructor
public class MaidResponse {
    @Getter
    @Setter
    private String id;
    @Getter
    @Setter
    private String name;
    @Getter
    @Setter
    private Gender gender;
    @Getter
    @Setter
    private LocationDto location;
    @Getter
    @Setter
    private double rating;
    @Getter
    @Setter
    private List<ServiceOfferingDto> services;
    @Getter
    @Setter
    private List<AvailabilityWindowDto> availability;
}
