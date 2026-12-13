package com.rupeek.maidbooking_interview.domain.pricing;

import com.rupeek.maidbooking_interview.domain.common.Money;
import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import com.rupeek.maidbooking_interview.domain.common.TimeSlot;
import com.rupeek.maidbooking_interview.domain.maid.Maid;

public interface PricingStrategy {
    Money priceFor(Maid maid, ServiceType serviceType, TimeSlot slot);
}
