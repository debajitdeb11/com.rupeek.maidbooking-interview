package com.rupeek.maidbooking_interview.domain.pricing;

import com.rupeek.maidbooking_interview.domain.common.Money;
import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import com.rupeek.maidbooking_interview.domain.common.TimeSlot;
import com.rupeek.maidbooking_interview.domain.maid.Maid;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class FlatHourlyPricingStrategy implements PricingStrategy {
    private static final BigDecimal MINUTES_PER_HOUR = BigDecimal.valueOf(60);

    @Override
    public Money priceFor(Maid maid, ServiceType serviceType, TimeSlot slot) {
        Money hourlyRate = maid.hourlyRateFor(serviceType)
                .orElseThrow(() -> new IllegalArgumentException("Maid does not offer " + serviceType));
        BigDecimal hours = BigDecimal.valueOf(slot.getDuration().toMinutes())
                .divide(MINUTES_PER_HOUR, 4, RoundingMode.HALF_UP);

        return hourlyRate.multiply(hours);
    }
}
