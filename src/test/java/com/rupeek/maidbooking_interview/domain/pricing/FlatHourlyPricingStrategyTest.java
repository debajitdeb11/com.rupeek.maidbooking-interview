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
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FlatHourlyPricingStrategyTest {

    private final FlatHourlyPricingStrategy strategy = new FlatHourlyPricingStrategy();

    @Test
    void shouldPriceNinetyMinutesAtTwoHundredPerHourAsThreeHundred() {
        Maid maid = defaultMaid(); // CLEANING at 200.00/h

        Money price = strategy.priceFor(maid, ServiceType.CLEANING, slot(MONDAY, 10, 0, 11, 30));

        assertThat(price).isEqualTo(inr("300.00"));
    }

    @Test
    void shouldPriceExactAndFractionalHours() {
        Maid maid = defaultMaid(); // DISHWASHING at 150.00/h

        assertThat(strategy.priceFor(maid, ServiceType.DISHWASHING, slot(MONDAY, 9, 10)))
                .isEqualTo(inr("150.00"));
        assertThat(strategy.priceFor(maid, ServiceType.CLEANING, slot(MONDAY, 9, 0, 9, 45)))
                .isEqualTo(inr("150.00"));
    }

    @Test
    void shouldRejectServiceNotOfferedByMaid() {
        Maid maid = defaultMaid(); // does not offer COOKING

        assertThatThrownBy(() -> strategy.priceFor(maid, ServiceType.COOKING, slot(MONDAY, 10, 11)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("COOKING");
    }
}
