package com.rupeek.maidbooking_interview.application;

import com.rupeek.maidbooking_interview.domain.maid.Maid;
import com.rupeek.maidbooking_interview.domain.maid.MaidRepository;
import com.rupeek.maidbooking_interview.domain.search.MaidFilter;
import com.rupeek.maidbooking_interview.domain.search.SearchCriteria;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class MaidSearchService {
    private final MaidRepository maidRepository;
    private final List<MaidFilter> filters;

    public List<Maid> search(SearchCriteria criteria) {
        List<MaidFilter> applicableFilters = filters.stream()
                .filter(filter -> filter.isApplicable(criteria))
                .toList();

        return maidRepository.findAll().stream()
                .filter(maid -> applicableFilters.stream().allMatch(filter -> filter.matches(maid, criteria)))
                .toList();
    }
}
