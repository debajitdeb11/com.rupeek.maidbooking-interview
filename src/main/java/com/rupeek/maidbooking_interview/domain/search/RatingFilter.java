package com.rupeek.maidbooking_interview.domain.search;

import com.rupeek.maidbooking_interview.domain.maid.Maid;

public class RatingFilter implements MaidFilter {
    @Override
    public boolean isApplicable(SearchCriteria criteria) {
        return criteria.getMinRating() != null;
    }

    @Override
    public boolean matches(Maid maid, SearchCriteria searchCriteria) {
        return maid.getRating() >= searchCriteria.getMinRating();
    }
}
