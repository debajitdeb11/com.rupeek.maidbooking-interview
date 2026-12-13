package com.rupeek.maidbooking_interview.domain.booking;

import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import com.rupeek.maidbooking_interview.domain.maid.Maid;
import com.rupeek.maidbooking_interview.domain.pricing.FlatHourlyPricingStrategy;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;

import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.FIXED_CLOCK;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.defaultMaid;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.inr;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.scheduledCommand;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ScheduledBookingStrategyTest {

    private final ScheduledBookingStrategy strategy =
            new ScheduledBookingStrategy(FIXED_CLOCK, new FlatHourlyPricingStrategy());

    @Test
    void shouldBuildScheduledBookingInTheFuture() {
        Maid maid = defaultMaid();
        LocalDateTime futureStart = LocalDateTime.now(FIXED_CLOCK).plusHours(2);
        BookingCommand cmd = scheduledCommand(maid.getId(), ServiceType.CLEANING, futureStart, Duration.ofHours(2));

        Booking booking = strategy.build(cmd, maid);

        assertThat(booking).isInstanceOf(ScheduledBooking.class);
        assertThat(booking.type()).isEqualTo(BookingType.SCHEDULED);
        assertThat(booking.getOccurrences()).hasSize(1);
        assertThat(booking.getOccurrences().getFirst().getSlot().getStartTime()).isEqualTo(futureStart);
        assertThat(booking.getOccurrences().getFirst().getSlot().getEndTime()).isEqualTo(futureStart.plusHours(2));
        assertThat(booking.getOccurrences().getFirst().getPrice()).isEqualTo(inr("400.00"));
    }

    @Test
    void shouldRejectScheduledBookingInThePastOrAtNow() {
        Maid maid = defaultMaid();
        LocalDateTime now = LocalDateTime.now(FIXED_CLOCK);

        BookingCommand pastCmd = scheduledCommand(maid.getId(), ServiceType.CLEANING, now.minusMinutes(1), Duration.ofHours(1));
        BookingCommand presentCmd = scheduledCommand(maid.getId(), ServiceType.CLEANING, now, Duration.ofHours(1));

        assertThatThrownBy(() -> strategy.build(pastCmd, maid))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> strategy.build(presentCmd, maid))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
