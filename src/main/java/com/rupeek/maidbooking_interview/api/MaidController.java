package com.rupeek.maidbooking_interview.api;

import com.rupeek.maidbooking_interview.api.mapper.MaidMapper;
import com.rupeek.maidbooking_interview.application.MaidSearchService;
import com.rupeek.maidbooking_interview.application.MaidService;
import com.rupeek.maidbooking_interview.dto.request.MaidSearchParams;
import com.rupeek.maidbooking_interview.dto.request.OnboardMaidRequest;
import com.rupeek.maidbooking_interview.dto.response.MaidResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/maids")
@AllArgsConstructor
public class MaidController {
    private final MaidService maidService;
    private final MaidSearchService maidSearchService;
    private final MaidMapper maidMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MaidResponse onboard(@Valid @RequestBody OnboardMaidRequest request) {
        return maidMapper.toResponse(maidService.onboard(maidMapper.toDomain(request)));
    }

    @GetMapping("/search")
    public List<MaidResponse> search(MaidSearchParams params) {
        return maidSearchService.search(maidMapper.toCriteria(params)).stream()
                .map(maidMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public MaidResponse get(@PathVariable String id) {
        return maidMapper.toResponse(maidService.get(id));
    }
}
