package com.rupeek.maidbooking_interview.application;

import com.rupeek.maidbooking_interview.domain.availability.AvailabilityService;
import com.rupeek.maidbooking_interview.domain.booking.BookingCommand;
import com.rupeek.maidbooking_interview.domain.booking.BookingRepository;
import com.rupeek.maidbooking_interview.domain.booking.BookingStrategyRegistry;
import com.rupeek.maidbooking_interview.domain.booking.ScheduledBookingStrategy;
import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import com.rupeek.maidbooking_interview.domain.common.SlotNotAvailableException;
import com.rupeek.maidbooking_interview.domain.maid.Maid;
import com.rupeek.maidbooking_interview.domain.maid.MaidRepository;
import com.rupeek.maidbooking_interview.domain.pricing.FlatHourlyPricingStrategy;
import com.rupeek.maidbooking_interview.infrastructure.persistence.InMemoryBookingRepository;
import com.rupeek.maidbooking_interview.infrastructure.persistence.InMemoryMaidRepository;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.FIXED_CLOCK;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.MONDAY;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.defaultMaid;
import static com.rupeek.maidbooking_interview.fixtures.MaidFixtures.scheduledCommand;
import static org.assertj.core.api.Assertions.assertThat;

class BookingConcurrencyTest {

    @Test
    void shouldAllowExactlyOneBookingWhenTenThreadsContendForSameMaidAndSlot() throws InterruptedException {
        MaidRepository maidRepository = new InMemoryMaidRepository();
        BookingRepository bookingRepository = new InMemoryBookingRepository();
        BookingStrategyRegistry registry = new BookingStrategyRegistry(List.of(
                new ScheduledBookingStrategy(FIXED_CLOCK, new FlatHourlyPricingStrategy())
        ));
        BookingService bookingService = new BookingService(
                maidRepository,
                bookingRepository,
                registry,
                new AvailabilityService(bookingRepository),
                new MaidLockManager()
        );
        Maid maid = maidRepository.save(defaultMaid());

        int threadCount = 10;
        LocalDateTime contestedStart = MONDAY.atTime(10, 0);
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);

        AtomicInteger successes = new AtomicInteger();
        List<Throwable> failures = Collections.synchronizedList(new ArrayList<>());

        try {
            for (int i = 0; i < threadCount; i++) {
                final int index = i;
                executor.submit(() -> {
                    try {
                        BookingCommand cmd = scheduledCommand(
                                maid.getId(),
                                ServiceType.CLEANING,
                                contestedStart,
                                Duration.ofHours(1)
                        );
                        cmd.setCustomerId("customer-" + index);

                        readyLatch.countDown();
                        startGate.await();

                        bookingService.create(cmd);
                        successes.incrementAndGet();
                    } catch (Throwable t) {
                        failures.add(t);
                    } finally {
                        doneLatch.countDown();
                    }
                });
            }

            assertThat(readyLatch.await(5, TimeUnit.SECONDS)).isTrue();
            startGate.countDown();
            assertThat(doneLatch.await(10, TimeUnit.SECONDS)).isTrue();
        } finally {
            executor.shutdownNow();
        }

        assertThat(successes.get()).isEqualTo(1);
        assertThat(failures)
                .hasSize(threadCount - 1)
                .allSatisfy(error -> assertThat(error).isInstanceOf(SlotNotAvailableException.class));
        assertThat(bookingRepository.findActiveByMaidId(maid.getId())).hasSize(1);
    }
}
