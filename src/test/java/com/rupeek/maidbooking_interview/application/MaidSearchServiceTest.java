package com.rupeek.maidbooking_interview.application;

import com.rupeek.maidbooking_interview.domain.availability.AvailabilityService;
import com.rupeek.maidbooking_interview.domain.booking.BookingOccurrence;
import com.rupeek.maidbooking_interview.domain.booking.BookingRepository;
import com.rupeek.maidbooking_interview.domain.booking.ScheduledBooking;
import com.rupeek.maidbooking_interview.domain.common.Gender;
import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import com.rupeek.maidbooking_interview.domain.maid.Maid;
import com.rupeek.maidbooking_interview.domain.maid.MaidRepository;
import com.rupeek.maidbooking_interview.domain.maid.ServiceOffering;
import com.rupeek.maidbooking_interview.domain.search.AvailabilityFilter;
import com.rupeek.maidbooking_interview.domain.search.LocalityFilter;
import com.rupeek.maidbooking_interview.domain.search.RatingFilter;
import com.rupeek.maidbooking_interview.domain.search.SearchCriteria;
import com.rupeek.maidbooking_interview.domain.search.ServiceTypeFilter;
import com.rupeek.maidbooking_interview.infrastructure.persistence.InMemoryBookingRepository;
import com.rupeek.maidbooking_interview.infrastructure.persistence.InMemoryMaidRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.DEFAULT_CUSTOMER_ID;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.MONDAY;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.inr;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.maid;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.slot;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.weekdayWindows;
import static org.assertj.core.api.Assertions.assertThat;

class MaidSearchServiceTest {

    private MaidRepository maidRepository;
    private BookingRepository bookingRepository;
    private MaidSearchService searchService;

    private Maid freeMatchingMaid;
    private Maid busyMatchingMaid;
    private Maid otherLocalityMaid;
    private Maid priceyMaleMaid;

    @BeforeEach
    void setUp() {
        maidRepository = new InMemoryMaidRepository();
        bookingRepository = new InMemoryBookingRepository();
        AvailabilityService availabilityService = new AvailabilityService(bookingRepository);

        searchService = new MaidSearchService(maidRepository, List.of(
                new LocalityFilter(),
                new ServiceTypeFilter(),
                new RatingFilter(),
                new PriceRangeFilter(),
                new SkillFilter(),
                new GenderFilter(),
                new AvailabilityFilter(availabilityService)
        ));

        Set<ServiceOffering> standardOfferings = Set.of(
                new ServiceOffering(ServiceType.CLEANING, inr("200.00")),
                new ServiceOffering(ServiceType.COOKING, inr("250.00"))
        );

        freeMatchingMaid = maidRepository.save(maid(
                "m-free", "Asha", Gender.FEMALE, "Koramangala", 4.8, standardOfferings, weekdayWindows(8, 20)
        ));
        busyMatchingMaid = maidRepository.save(maid(
                "m-busy", "Kavita", Gender.FEMALE, "Koramangala", 4.9, standardOfferings, weekdayWindows(8, 20)
        ));
        otherLocalityMaid = maidRepository.save(maid(
                "m-loc", "Meena", Gender.FEMALE, "Indiranagar", 4.9, standardOfferings, weekdayWindows(8, 20)
        ));
        priceyMaleMaid = maidRepository.save(maid(
                "m-male", "Raju", Gender.MALE, "Koramangala", 4.6,
                Set.of(new ServiceOffering(ServiceType.CLEANING, inr("350.00"))),
                weekdayWindows(8, 20)
        ));

        bookingRepository.save(new ScheduledBooking(
                DEFAULT_CUSTOMER_ID,
                busyMatchingMaid.getId(),
                ServiceType.CLEANING,
                new BookingOccurrence(slot(MONDAY, 10, 12), inr("400.00"))
        ));
    }

    @Test
    void shouldReturnAllMaidsWhenNoCriteriaProvided() {
        List<Maid> results = searchService.search(new SearchCriteria());

        assertThat(results).containsExactlyInAnyOrder(
                freeMatchingMaid, busyMatchingMaid, otherLocalityMaid, priceyMaleMaid
        );
    }

    @Test
    void shouldCombineAllFiltersAndExcludeBusyMaid() {
        SearchCriteria criteria = new SearchCriteria();
        criteria.setLocality("koramangala");
        criteria.setServiceType(ServiceType.CLEANING);
        criteria.setMinRating(4.5);
        criteria.setMaxHourlyPrice(new BigDecimal("220.00"));
        criteria.setSkills(Set.of(ServiceType.CLEANING, ServiceType.COOKING));
        criteria.setGender(Gender.FEMALE);
        criteria.setTimeSlot(slot(MONDAY, 10, 11));

        List<Maid> results = searchService.search(criteria);

        assertThat(results).containsExactly(freeMatchingMaid);
    }

    @Test
    void shouldIncludeMaidWhoseConflictingBookingWasCancelled() {
        ScheduledBooking cancelled = new ScheduledBooking(
                DEFAULT_CUSTOMER_ID,
                otherLocalityMaid.getId(),
                ServiceType.CLEANING,
                new BookingOccurrence(slot(MONDAY, 10, 12), inr("400.00"))
        );
        cancelled.cancelAll();
        bookingRepository.save(cancelled);

        SearchCriteria criteria = new SearchCriteria();
        criteria.setLocality("Indiranagar");
        criteria.setTimeSlot(slot(MONDAY, 10, 11));

        List<Maid> results = searchService.search(criteria);

        assertThat(results).containsExactly(otherLocalityMaid);
    }
}
