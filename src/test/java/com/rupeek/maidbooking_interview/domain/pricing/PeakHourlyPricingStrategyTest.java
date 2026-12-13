package com.rupeek.maidbooking_interview.domain.pricing;

import com.rupeek.maidbooking_interview.domain.common.Money;
import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import com.rupeek.maidbooking_interview.domain.maid.Maid;
import org.junit.jupiter.api.Test;

import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.MONDAY;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.defaultMaid;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.inr;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.slot;
import static org.assertj.core.api.Assertions.assertThat;

class PeakHourlyPricingStrategyTest {

    private final PeakHourlyPricingStrategy strategy =
            new PeakHourlyPricingStrategy(new FlatHourlyPricingStrategy());

    @Test
    void shouldApplyPeakSurchargeWhenSlotStartsBetweenFiveAndNinePm() {
        Maid maid = defaultMaid(); // CLEANING at 200.00/h

        Money atFivePm = strategy.priceFor(maid, ServiceType.CLEANING, slot(MONDAY, 17, 18));
        Money ninetyMinsInPeak = strategy.priceFor(maid, ServiceType.CLEANING, slot(MONDAY, 18, 0, 19, 30));
        Money startingJustBeforeNinePm = strategy.priceFor(maid, ServiceType.CLEANING, slot(MONDAY, 20, 30, 21, 30));

        assertThat(atFivePm).isEqualTo(inr("250.00"));
        assertThat(ninetyMinsInPeak).isEqualTo(inr("375.00"));
        assertThat(startingJustBeforeNinePm).isEqualTo(inr("250.00"));
    }

    @Test
    void shouldChargeBasePriceOutsidePeakStartWindow() {
        Maid maid = defaultMaid(); // CLEANING at 200.00/h

        Money morning = strategy.priceFor(maid, ServiceType.CLEANING, slot(MONDAY, 10, 11));
        Money startsBeforePeakOverlapsPeak = strategy.priceFor(maid, ServiceType.CLEANING, slot(MONDAY, 16, 18));
        Money atNinePmBoundary = strategy.priceFor(maid, ServiceType.CLEANING, slot(MONDAY, 21, 22));

        assertThat(morning).isEqualTo(inr("200.00"));
        assertThat(startsBeforePeakOverlapsPeak).isEqualTo(inr("400.00"));
        assertThat(atNinePmBoundary).isEqualTo(inr("200.00"));
    }
}
