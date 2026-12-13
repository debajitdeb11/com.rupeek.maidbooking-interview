package com.rupeek.maidbooking_interview.domain.pricing;

import com.rupeek.maidbooking_interview.domain.common.Money;
import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import com.rupeek.maidbooking_interview.domain.common.TimeSlot;
import com.rupeek.maidbooking_interview.domain.maid.Maid;
import lombok.AllArgsConstructor;

import java.time.LocalTime;

// Adds a surcharge on top of the base pricing when the slot starts in peak hours
@AllArgsConstructor
public class PeakHourlyPricingStrategy implements PricingStrategy {
    private static final LocalTime PEAK_START = LocalTime.of(17, 0);
    private static final LocalTime PEAK_END = LocalTime.of(21, 0);
    private static final int PEAK_PERCENT = 125;

    private final PricingStrategy basePricing;

    @Override
    public Money priceFor(Maid maid, ServiceType serviceType, TimeSlot slot) {
        Money basePrice = basePricing.priceFor(maid, serviceType, slot);

        return isPeak(slot) ? basePrice.percentage(PEAK_PERCENT) : basePrice;
    }

    private boolean isPeak(TimeSlot slot) {
        LocalTime start = slot.getStartTime().toLocalTime();
        return !start.isBefore(PEAK_START) && start.isBefore(PEAK_END);
    }
}
