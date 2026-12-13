package com.rupeek.maidbooking_interview.domain.search;

import com.rupeek.maidbooking_interview.domain.maid.Maid;

public class ServiceTypeFilter implements MaidFilter {
    @Override
    public boolean isApplicable(SearchCriteria criteria) {
        return criteria.getServiceType() != null;
    }

    @Override
    public boolean matches(Maid maid, SearchCriteria searchCriteria) {
        return maid.offers(searchCriteria.getServiceType());
    }
}
