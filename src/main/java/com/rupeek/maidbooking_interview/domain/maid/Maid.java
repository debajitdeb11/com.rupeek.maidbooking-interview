package com.rupeek.maidbooking_interview.domain.maid;

import com.rupeek.maidbooking_interview.domain.common.Gender;
import com.rupeek.maidbooking_interview.domain.common.Location;
import com.rupeek.maidbooking_interview.domain.common.Money;
import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import com.rupeek.maidbooking_interview.domain.common.TimeSlot;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class Maid {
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
    private Location location;
    @Getter
    @Setter
    private double rating;
    @Getter
    @Setter
    private Set<ServiceOffering> serviceOfferings;
    @Getter
    @Setter
    private List<AvailabilityWindow> workingWindows;

    public boolean offers(ServiceType serviceType) {
        return serviceOfferings.stream().anyMatch(offering -> offering.getServiceType().equals(serviceType));
    }

    public Optional<Money> hourlyRateFor(ServiceType serviceType) {
        return serviceOfferings.stream()
                .filter(offering -> offering.getServiceType().equals(serviceType))
                .map(ServiceOffering::getHourlyRate)
                .findFirst();
    }

    public boolean worksDuring(TimeSlot timeSlot) {
        return workingWindows.stream().anyMatch(window -> window.covers(timeSlot));
    }

    public Set<ServiceType> skills() {
        return serviceOfferings.stream().map(ServiceOffering::getServiceType).collect(Collectors.toSet());
    }

}
