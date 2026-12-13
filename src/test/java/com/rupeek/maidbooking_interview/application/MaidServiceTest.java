package com.rupeek.maidbooking_interview.application;

import com.rupeek.maidbooking_interview.domain.common.Gender;
import com.rupeek.maidbooking_interview.domain.common.ResourceNotFoundException;
import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import com.rupeek.maidbooking_interview.domain.maid.Maid;
import com.rupeek.maidbooking_interview.domain.maid.MaidRepository;
import com.rupeek.maidbooking_interview.domain.maid.ServiceOffering;
import com.rupeek.maidbooking_interview.infrastructure.persistence.InMemoryMaidRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.inr;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.maid;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.weekdayWindows;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MaidServiceTest {

    private MaidRepository maidRepository;
    private MaidService maidService;

    @BeforeEach
    void setUp() {
        maidRepository = new InMemoryMaidRepository();
        maidService = new MaidService(maidRepository);
    }

    @Test
    void shouldOnboardMaidWithGeneratedIdAndRetrieveIt() {
        Maid candidate = maid(
                null,
                "Lata",
                Gender.FEMALE,
                "HSR",
                4.5,
                Set.of(new ServiceOffering(ServiceType.CLEANING, inr("200.00"))),
                weekdayWindows(8, 18)
        );

        Maid saved = maidService.onboard(candidate);

        assertThat(saved.getId()).isNotBlank();
        assertThat(maidService.get(saved.getId())).isSameAs(saved);
    }

    @Test
    void shouldRejectDuplicateServiceTypesDuringOnboarding() {
        Maid invalid = maid(
                null,
                "Lata",
                Gender.FEMALE,
                "HSR",
                4.5,
                Set.of(
                        new ServiceOffering(ServiceType.CLEANING, inr("200.00")),
                        new ServiceOffering(ServiceType.CLEANING, inr("250.00"))
                ),
                weekdayWindows(8, 18)
        );

        assertThatThrownBy(() -> maidService.onboard(invalid))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowResourceNotFoundForUnknownMaid() {
        assertThatThrownBy(() -> maidService.get("unknown-id"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
