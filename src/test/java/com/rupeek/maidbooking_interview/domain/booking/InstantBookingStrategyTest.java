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
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.instantCommand;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InstantBookingStrategyTest {

    private final InstantBookingStrategy strategy =
            new InstantBookingStrategy(FIXED_CLOCK, new FlatHourlyPricingStrategy());

    @Test
    void shouldStartInstantBookingAtClockNowAndComputePrice() {
        Maid maid = defaultMaid();
        BookingCommand cmd = instantCommand(maid.getId(), ServiceType.CLEANING, Duration.ofMinutes(90));

        Booking booking = strategy.build(cmd, maid);

        LocalDateTime expectedStart = LocalDateTime.now(FIXED_CLOCK);
        assertThat(booking).isInstanceOf(InstantBooking.class);
        assertThat(booking.type()).isEqualTo(BookingType.INSTANT);
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.PENDING_PAYMENT);
        assertThat(booking.getOccurrences()).hasSize(1);

        BookingOccurrence occurrence = booking.getOccurrences().getFirst();
        assertThat(occurrence.getSlot().getStartTime()).isEqualTo(expectedStart);
        assertThat(occurrence.getSlot().getEndTime()).isEqualTo(expectedStart.plusMinutes(90));
        assertThat(occurrence.getPrice()).isEqualTo(inr("300.00"));
    }

    @Test
    void shouldRejectNonPositiveDuration() {
        Maid maid = defaultMaid();
        BookingCommand cmd = instantCommand(maid.getId(), ServiceType.CLEANING, Duration.ZERO);

        assertThatThrownBy(() -> strategy.build(cmd, maid))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
