package com.rupeek.maidbooking_interview.domain.search;

import com.rupeek.maidbooking_interview.domain.common.Gender;
import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import com.rupeek.maidbooking_interview.domain.common.TimeSlot;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Set;

public class SearchCriteria {
    @Getter
    @Setter
    private String locality;
    @Getter
    @Setter
    private ServiceType serviceType;
    @Getter
    @Setter
    private TimeSlot timeSlot;
    @Getter
    @Setter
    private Double minRating;
    @Getter
    @Setter
    private BigDecimal maxHourlyPrice;
    @Getter
    @Setter
    private Gender gender;
    @Getter
    @Setter
    private Set<ServiceType> skills;
}
