package com.rupeek.maidbooking_interview.domain.booking;

import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import com.rupeek.maidbooking_interview.domain.maid.Maid;
import com.rupeek.maidbooking_interview.domain.pricing.FlatHourlyPricingStrategy;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.Set;

import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.MONDAY;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.defaultMaid;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.inr;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.recurringCommand;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RecurringBookingStrategyTest {

    private final RecurringBookingStrategy strategy =
            new RecurringBookingStrategy(new FlatHourlyPricingStrategy());

    @Test
    void shouldBuildOccurrencesPricedViaFlatHourlyPricingStrategy() {
        Maid maid = defaultMaid();
        RecurrenceRule rule = new RecurrenceRule(
                Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY),
                LocalTime.of(10, 0),
                Duration.ofMinutes(90),
                MONDAY,
                MONDAY.plusDays(6)
        );
        BookingCommand cmd = recurringCommand(maid.getId(), ServiceType.CLEANING, rule);

        Booking booking = strategy.build(cmd, maid);

        assertThat(booking).isInstanceOf(RecurringBooking.class);
        assertThat(booking.type()).isEqualTo(BookingType.RECURRING);
        assertThat(booking.getOccurrences()).hasSize(3);
        assertThat(booking.getOccurrences())
                .allSatisfy(occ -> assertThat(occ.getPrice()).isEqualTo(inr("300.00")));
    }

    @Test
    void shouldRejectMissingRecurrenceRule() {
        Maid maid = defaultMaid();
        BookingCommand cmd = recurringCommand(maid.getId(), ServiceType.CLEANING, null);

        assertThatThrownBy(() -> strategy.build(cmd, maid))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
