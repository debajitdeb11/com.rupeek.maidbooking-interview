package com.rupeek.maidbooking_interview.infrastructure.config;

import com.rupeek.maidbooking_interview.domain.availability.AvailabilityService;
import com.rupeek.maidbooking_interview.domain.booking.BookingRepository;
import com.rupeek.maidbooking_interview.domain.booking.BookingStrategy;
import com.rupeek.maidbooking_interview.domain.booking.BookingStrategyRegistry;
import com.rupeek.maidbooking_interview.domain.booking.InstantBookingStrategy;
import com.rupeek.maidbooking_interview.domain.booking.RecurringBookingStrategy;
import com.rupeek.maidbooking_interview.domain.booking.ScheduledBookingStrategy;
import com.rupeek.maidbooking_interview.domain.cancellation.CancellationPolicy;
import com.rupeek.maidbooking_interview.domain.cancellation.TimeBasedCancellationPolicy;
import com.rupeek.maidbooking_interview.domain.payment.CardPaymentHandler;
import com.rupeek.maidbooking_interview.domain.payment.PaymentMethodHandler;
import com.rupeek.maidbooking_interview.domain.payment.PaymentMethodRegistry;
import com.rupeek.maidbooking_interview.domain.payment.UpiPaymentHandler;
import com.rupeek.maidbooking_interview.domain.payment.WalletPaymentHandler;
import com.rupeek.maidbooking_interview.domain.pricing.FlatHourlyPricingStrategy;
import com.rupeek.maidbooking_interview.domain.pricing.PricingStrategy;
import com.rupeek.maidbooking_interview.domain.search.AvailabilityFilter;
import com.rupeek.maidbooking_interview.domain.search.LocalityFilter;
import com.rupeek.maidbooking_interview.domain.search.MaidFilter;
import com.rupeek.maidbooking_interview.domain.search.RatingFilter;
import com.rupeek.maidbooking_interview.domain.search.ServiceTypeFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.util.List;

// Wires the framework free domain classes. Adding a filter / strategy / handler = add one @Bean here.
@Configuration
public class AppConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public PricingStrategy pricingStrategy() {
        return new FlatHourlyPricingStrategy();
    }

    @Bean
    public CancellationPolicy cancellationPolicy(Clock clock) {
        return new TimeBasedCancellationPolicy(clock.getZone());
    }

    @Bean
    public AvailabilityService availabilityService(BookingRepository bookingRepository) {
        return new AvailabilityService(bookingRepository);
    }

    // ---- booking types ----

    @Bean
    public BookingStrategy instantBookingStrategy(Clock clock, PricingStrategy pricingStrategy) {
        return new InstantBookingStrategy(clock, pricingStrategy);
    }

    @Bean
    public BookingStrategy scheduledBookingStrategy(Clock clock, PricingStrategy pricingStrategy) {
        return new ScheduledBookingStrategy(clock, pricingStrategy);
    }

    @Bean
    public BookingStrategy recurringBookingStrategy(PricingStrategy pricingStrategy) {
        return new RecurringBookingStrategy(pricingStrategy);
    }

    @Bean
    public BookingStrategyRegistry bookingStrategyRegistry(List<BookingStrategy> strategies) {
        return new BookingStrategyRegistry(strategies);
    }

    // ---- payment methods ----

    @Bean
    public PaymentMethodHandler cardPaymentHandler() {
        return new CardPaymentHandler();
    }

    @Bean
    public PaymentMethodHandler upiPaymentHandler() {
        return new UpiPaymentHandler();
    }

    @Bean
    public PaymentMethodHandler walletPaymentHandler() {
        return new WalletPaymentHandler();
    }

    @Bean
    public PaymentMethodRegistry paymentMethodRegistry(List<PaymentMethodHandler> handlers) {
        return new PaymentMethodRegistry(handlers);
    }

    // ---- search filters (cheap ones first, availability last) ----

    @Bean
    public MaidFilter localityFilter() {
        return new LocalityFilter();
    }

    @Bean
    public MaidFilter serviceTypeFilter() {
        return new ServiceTypeFilter();
    }

    @Bean
    public MaidFilter ratingFilter() {
        return new RatingFilter();
    }

    @Bean
    public MaidFilter availabilityFilter(AvailabilityService availabilityService) {
        return new AvailabilityFilter(availabilityService);
    }
}
