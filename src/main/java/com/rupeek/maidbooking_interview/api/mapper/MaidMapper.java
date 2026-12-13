package com.rupeek.maidbooking_interview.api.mapper;

import com.rupeek.maidbooking_interview.domain.common.Location;
import com.rupeek.maidbooking_interview.domain.common.Money;
import com.rupeek.maidbooking_interview.domain.common.TimeSlot;
import com.rupeek.maidbooking_interview.domain.maid.AvailabilityWindow;
import com.rupeek.maidbooking_interview.domain.maid.Maid;
import com.rupeek.maidbooking_interview.domain.maid.ServiceOffering;
import com.rupeek.maidbooking_interview.domain.search.SearchCriteria;
import com.rupeek.maidbooking_interview.dto.request.AvailabilityWindowDto;
import com.rupeek.maidbooking_interview.dto.request.LocationDto;
import com.rupeek.maidbooking_interview.dto.request.MaidSearchParams;
import com.rupeek.maidbooking_interview.dto.request.OnboardMaidRequest;
import com.rupeek.maidbooking_interview.dto.request.ServiceOfferingDto;
import com.rupeek.maidbooking_interview.dto.response.MaidResponse;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class MaidMapper {

    public Maid toDomain(OnboardMaidRequest request) {
        Maid maid = new Maid();
        maid.setName(request.getName());
        maid.setGender(request.getGender());
        maid.setLocation(toLocation(request.getLocation()));
        maid.setServiceOfferings(toOfferings(request.getServices()));
        maid.setWorkingWindows(toWindows(request.getAvailability()));

        return maid;
    }

    public MaidResponse toResponse(Maid maid) {
        return new MaidResponse(
                maid.getId(),
                maid.getName(),
                maid.getGender(),
                toLocationDto(maid.getLocation()),
                maid.getRating(),
                maid.getServiceOfferings().stream().map(this::toOfferingDto).toList(),
                maid.getWorkingWindows().stream().map(this::toWindowDto).toList());
    }

    public SearchCriteria toCriteria(MaidSearchParams params) {
        SearchCriteria criteria = new SearchCriteria();
        criteria.setLocality(params.getLocality());
        criteria.setServiceType(params.getService());
        criteria.setTimeSlot(toTimeSlot(params));
        criteria.setMinRating(params.getMinRating());
        criteria.setMaxHourlyPrice(params.getMaxPrice());
        criteria.setGender(params.getGender());
        criteria.setSkills(params.getSkills());

        return criteria;
    }

    private TimeSlot toTimeSlot(MaidSearchParams params) {
        if (params.getStart() == null && params.getEnd() == null) {
            return null;
        }
        if (params.getStart() == null || params.getEnd() == null) {
            throw new IllegalArgumentException("Both start and end are required to filter by availability");
        }
        return new TimeSlot(params.getStart(), params.getEnd());
    }

    private Location toLocation(LocationDto dto) {
        return new Location(dto.getCity(), dto.getLocality(), dto.getPincode());
    }

    private LocationDto toLocationDto(Location location) {
        return new LocationDto(location.getCity(), location.getLocality(), location.getPincode());
    }

    private Set<ServiceOffering> toOfferings(List<ServiceOfferingDto> dtos) {
        return dtos.stream()
                .map(dto -> new ServiceOffering(dto.getType(), Money.of(dto.getHourlyRate())))
                .collect(Collectors.toSet());
    }

    private List<AvailabilityWindow> toWindows(List<AvailabilityWindowDto> dtos) {
        return dtos.stream()
                .map(dto -> new AvailabilityWindow(dto.getDay(), dto.getFrom(), dto.getTo()))
                .toList();
    }

    private ServiceOfferingDto toOfferingDto(ServiceOffering offering) {
        return new ServiceOfferingDto(offering.getServiceType(), offering.getHourlyRate().getAmount());
    }

    private AvailabilityWindowDto toWindowDto(AvailabilityWindow window) {
        return new AvailabilityWindowDto(window.getDay(), window.getFrom(), window.getTo());
    }
}
