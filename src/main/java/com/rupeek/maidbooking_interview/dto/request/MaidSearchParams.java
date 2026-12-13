package com.rupeek.maidbooking_interview.dto.request;

import com.rupeek.maidbooking_interview.domain.common.Gender;
import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

public class MaidSearchParams {
    @Getter
    @Setter
    private String locality;
    @Getter
    @Setter
    private ServiceType service;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    @Getter
    @Setter
    private LocalDateTime start;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    @Getter
    @Setter
    private LocalDateTime end;
    @Getter
    @Setter
    private Double minRating;
    @Getter
    @Setter
    private BigDecimal maxPrice;
    @Getter
    @Setter
    private Gender gender;
    @Getter
    @Setter
    private Set<ServiceType> skills;
}
