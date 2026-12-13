package com.rupeek.maidbooking_interview.domain.search;

import com.rupeek.maidbooking_interview.domain.maid.Maid;

public class LocalityFilter implements MaidFilter {
    @Override
    public boolean isApplicable(SearchCriteria criteria) {
        return criteria.getLocality() != null && !criteria.getLocality().isBlank();
    }

    @Override
    public boolean matches(Maid maid, SearchCriteria searchCriteria) {
        return maid.getLocation().getLocality().equalsIgnoreCase(searchCriteria.getLocality());
    }
}
