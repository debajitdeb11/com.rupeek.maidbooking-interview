package com.rupeek.maidbooking_interview.domain.booking;

import com.rupeek.maidbooking_interview.domain.pricing.FlatHourlyPricingStrategy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.FIXED_CLOCK;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BookingStrategyRegistryTest {

    @Test
    void shouldReturnRegisteredStrategyAndRejectUnsupportedType() {
        FlatHourlyPricingStrategy pricing = new FlatHourlyPricingStrategy();
        BookingStrategy instant = new InstantBookingStrategy(FIXED_CLOCK, pricing);
        BookingStrategy scheduled = new ScheduledBookingStrategy(FIXED_CLOCK, pricing);
        BookingStrategyRegistry registry = new BookingStrategyRegistry(List.of(instant, scheduled));

        assertThat(registry.forType(BookingType.INSTANT)).isSameAs(instant);
        assertThat(registry.forType(BookingType.SCHEDULED)).isSameAs(scheduled);
        assertThatThrownBy(() -> registry.forType(BookingType.RECURRING))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unsupported booking type");
    }
}
