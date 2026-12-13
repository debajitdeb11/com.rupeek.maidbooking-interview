package com.rupeek.maidbooking_interview.domain.maid;

import com.rupeek.maidbooking_interview.domain.common.Money;
import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
public class ServiceOffering {
    @Getter
    @Setter
    private ServiceType serviceType;
    @Getter
    @Setter
    private Money hourlyRate;
}
