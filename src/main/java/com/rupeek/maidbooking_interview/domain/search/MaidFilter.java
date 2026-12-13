package com.rupeek.maidbooking_interview.domain.search;

import com.rupeek.maidbooking_interview.domain.maid.Maid;

public interface MaidFilter {
    boolean isApplicable(SearchCriteria criteria);
    boolean matches(Maid maid, SearchCriteria searchCriteria);
}
