package com.rupeek.maidbooking_interview.domain.search;

import com.rupeek.maidbooking_interview.domain.availability.AvailabilityService;
import com.rupeek.maidbooking_interview.domain.booking.BookingOccurrence;
import com.rupeek.maidbooking_interview.domain.booking.BookingRepository;
import com.rupeek.maidbooking_interview.domain.booking.ScheduledBooking;
import com.rupeek.maidbooking_interview.domain.common.Gender;
import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import com.rupeek.maidbooking_interview.domain.maid.Maid;
import com.rupeek.maidbooking_interview.infrastructure.persistence.InMemoryBookingRepository;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.DEFAULT_CUSTOMER_ID;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.MONDAY;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.defaultMaid;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.inr;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.slot;
import static org.assertj.core.api.Assertions.assertThat;

class MaidFiltersTest {

    private final Maid maid = defaultMaid(); // FEMALE, Koramangala, rating 4.7, CLEANING@200 & DISHWASHING@150

    @Nested
    class LocalityFilterTests {
        private final LocalityFilter filter = new LocalityFilter();

        @Test
        void shouldBeApplicableOnlyWhenLocalityIsNonBlank() {
            SearchCriteria criteria = new SearchCriteria();
            assertThat(filter.isApplicable(criteria)).isFalse();

            criteria.setLocality("   ");
            assertThat(filter.isApplicable(criteria)).isFalse();

            criteria.setLocality("koramangala");
            assertThat(filter.isApplicable(criteria)).isTrue();
            assertThat(filter.matches(maid, criteria)).isTrue();

            criteria.setLocality("Indiranagar");
            assertThat(filter.matches(maid, criteria)).isFalse();
        }
    }

    @Nested
    class ServiceTypeFilterTests {
        private final ServiceTypeFilter filter = new ServiceTypeFilter();

        @Test
        void shouldFilterByOfferedServiceType() {
            SearchCriteria criteria = new SearchCriteria();
            assertThat(filter.isApplicable(criteria)).isFalse();

            criteria.setServiceType(ServiceType.CLEANING);
            assertThat(filter.isApplicable(criteria)).isTrue();
            assertThat(filter.matches(maid, criteria)).isTrue();

            criteria.setServiceType(ServiceType.COOKING);
            assertThat(filter.matches(maid, criteria)).isFalse();
        }
    }

    @Nested
    class RatingFilterTests {
        private final RatingFilter filter = new RatingFilter();

        @Test
        void shouldFilterByMinimumRatingInclusive() {
            SearchCriteria criteria = new SearchCriteria();
            assertThat(filter.isApplicable(criteria)).isFalse();

            criteria.setMinRating(4.7);
            assertThat(filter.isApplicable(criteria)).isTrue();
            assertThat(filter.matches(maid, criteria)).isTrue();

            criteria.setMinRating(4.8);
            assertThat(filter.matches(maid, criteria)).isFalse();
        }
    }

    @Nested
    class AvailabilityFilterTests {
        @Test
        void shouldExcludeBusyMaidAndMatchFreeMaid() {
            BookingRepository bookingRepository = new InMemoryBookingRepository();
            AvailabilityFilter filter = new AvailabilityFilter(new AvailabilityService(bookingRepository));
            SearchCriteria criteria = new SearchCriteria();
            assertThat(filter.isApplicable(criteria)).isFalse();

            criteria.setTimeSlot(slot(MONDAY, 10, 12));
            assertThat(filter.isApplicable(criteria)).isTrue();
            assertThat(filter.matches(maid, criteria)).isTrue();

            bookingRepository.save(new ScheduledBooking(
                    DEFAULT_CUSTOMER_ID,
                    maid.getId(),
                    ServiceType.CLEANING,
                    new BookingOccurrence(slot(MONDAY, 11, 13), inr("400.00"))
            ));

            assertThat(filter.matches(maid, criteria)).isFalse();
        }
    }
}
