package com.rupeek.maidbooking_interview.application;

import com.rupeek.maidbooking_interview.domain.common.ResourceNotFoundException;
import com.rupeek.maidbooking_interview.domain.maid.Maid;
import com.rupeek.maidbooking_interview.domain.maid.MaidRepository;
import com.rupeek.maidbooking_interview.domain.maid.ServiceOffering;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
public class MaidService {
    private final MaidRepository maidRepository;

    public Maid onboard(Maid maid) {
        long distinctServices = maid.getServiceOfferings().stream().map(ServiceOffering::getServiceType).distinct().count();
        if (distinctServices != maid.getServiceOfferings().size()) {
            throw new IllegalArgumentException("A service type can be offered only once");
        }
        maid.setId(UUID.randomUUID().toString());

        return maidRepository.save(maid);
    }

    public Maid get(String id) {
        return maidRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Maid", id));
    }
}
