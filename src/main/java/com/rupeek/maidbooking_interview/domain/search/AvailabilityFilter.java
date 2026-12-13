package com.rupeek.maidbooking_interview.domain.search;

import com.rupeek.maidbooking_interview.domain.availability.AvailabilityService;
import com.rupeek.maidbooking_interview.domain.maid.Maid;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class AvailabilityFilter implements MaidFilter {
    private final AvailabilityService availabilityService;

    @Override
    public boolean isApplicable(SearchCriteria criteria) {
        return criteria.getTimeSlot() != null;
    }

    @Override
    public boolean matches(Maid maid, SearchCriteria searchCriteria) {
        return availabilityService.isAvailable(maid, searchCriteria.getTimeSlot());
    }
}
