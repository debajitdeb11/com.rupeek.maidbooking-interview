package com.rupeek.maidbooking_interview.fixtures;

import com.rupeek.maidbooking_interview.domain.booking.BookingCommand;
import com.rupeek.maidbooking_interview.domain.booking.BookingType;
import com.rupeek.maidbooking_interview.domain.booking.RecurrenceRule;
import com.rupeek.maidbooking_interview.domain.common.Gender;
import com.rupeek.maidbooking_interview.domain.common.Location;
import com.rupeek.maidbooking_interview.domain.common.Money;
import com.rupeek.maidbooking_interview.domain.common.ServiceType;
import com.rupeek.maidbooking_interview.domain.common.TimeSlot;
import com.rupeek.maidbooking_interview.domain.maid.AvailabilityWindow;
import com.rupeek.maidbooking_interview.domain.maid.Maid;
import com.rupeek.maidbooking_interview.domain.maid.ServiceOffering;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class MaidFixtures {
    public static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");
    public static final LocalDate MONDAY = LocalDate.of(2026, 1, 5);
    public static final Instant FIXED_INSTANT = LocalDateTime.of(2026, 1, 5, 8, 0).atZone(ZONE).toInstant();
    public static final Clock FIXED_CLOCK = Clock.fixed(FIXED_INSTANT, ZONE);
    public static final Currency INR = Currency.getInstance("INR");
    public static final Currency USD = Currency.getInstance("USD");

    public static final String DEFAULT_CUSTOMER_ID = "customer-1";
    public static final String DEFAULT_MAID_ID = "maid-1";

    private MaidFixtures() {
    }

    public static Money inr(String amount) {
        return Money.of(new BigDecimal(amount));
    }

    public static TimeSlot slot(LocalDate date, int startHour, int endHour) {
        return new TimeSlot(date.atTime(startHour, 0), date.atTime(endHour, 0));
    }

    public static TimeSlot slot(LocalDate date, int startHour, int startMinute, int endHour, int endMinute) {
        return new TimeSlot(date.atTime(startHour, startMinute), date.atTime(endHour, endMinute));
    }

    public static List<AvailabilityWindow> weekdayWindows(int fromHour, int toHour) {
        return List.of(
                new AvailabilityWindow(DayOfWeek.MONDAY, LocalTime.of(fromHour, 0), LocalTime.of(toHour, 0)),
                new AvailabilityWindow(DayOfWeek.TUESDAY, LocalTime.of(fromHour, 0), LocalTime.of(toHour, 0)),
                new AvailabilityWindow(DayOfWeek.WEDNESDAY, LocalTime.of(fromHour, 0), LocalTime.of(toHour, 0)),
                new AvailabilityWindow(DayOfWeek.THURSDAY, LocalTime.of(fromHour, 0), LocalTime.of(toHour, 0)),
                new AvailabilityWindow(DayOfWeek.FRIDAY, LocalTime.of(fromHour, 0), LocalTime.of(toHour, 0))
        );
    }

    public static List<AvailabilityWindow> allWeekWindows(int fromHour, int toHour) {
        return Arrays.stream(DayOfWeek.values())
                .map(day -> new AvailabilityWindow(day, LocalTime.of(fromHour, 0), LocalTime.of(toHour, 0)))
                .toList();
    }

    public static Maid defaultMaid() {
        return maid(
                DEFAULT_MAID_ID,
                "Asha",
                Gender.FEMALE,
                "Koramangala",
                4.7,
                Set.of(
                        new ServiceOffering(ServiceType.CLEANING, inr("200.00")),
                        new ServiceOffering(ServiceType.DISHWASHING, inr("150.00"))
                ),
                weekdayWindows(8, 20)
        );
    }

    public static Maid maid(String id,
                            String name,
                            Gender gender,
                            String locality,
                            double rating,
                            Set<ServiceOffering> offerings,
                            List<AvailabilityWindow> windows) {
        Maid maid = new Maid();
        maid.setId(id);
        maid.setName(name);
        maid.setGender(gender);
        maid.setLocation(new Location("Bengaluru", locality, "560034"));
        maid.setRating(rating);
        maid.setServiceOfferings(offerings);
        maid.setWorkingWindows(windows);
        return maid;
    }

    public static BookingCommand instantCommand(String maidId, ServiceType serviceType, Duration duration) {
        BookingCommand cmd = new BookingCommand();
        cmd.setBookingType(BookingType.INSTANT);
        cmd.setCustomerId(DEFAULT_CUSTOMER_ID);
        cmd.setMaidId(maidId);
        cmd.setServiceType(serviceType);
        cmd.setDuration(duration);
        return cmd;
    }

    public static BookingCommand scheduledCommand(String maidId,
                                                  ServiceType serviceType,
                                                  LocalDateTime start,
                                                  Duration duration) {
        BookingCommand cmd = new BookingCommand();
        cmd.setBookingType(BookingType.SCHEDULED);
        cmd.setCustomerId(DEFAULT_CUSTOMER_ID);
        cmd.setMaidId(maidId);
        cmd.setServiceType(serviceType);
        cmd.setStart(start);
        cmd.setDuration(duration);
        return cmd;
    }

    public static BookingCommand recurringCommand(String maidId,
                                                  ServiceType serviceType,
                                                  RecurrenceRule rule) {
        BookingCommand cmd = new BookingCommand();
        cmd.setBookingType(BookingType.RECURRING);
        cmd.setCustomerId(DEFAULT_CUSTOMER_ID);
        cmd.setMaidId(maidId);
        cmd.setServiceType(serviceType);
        cmd.setRecurrenceRule(rule);
        return cmd;
    }

    public static Map<String, String> validCardDetails() {
        return Map.of("cardNumber", "4111111111111111", "cvv", "123");
    }

    public static Map<String, String> failingCardDetails() {
        return Map.of("cardNumber", "4111111111110000", "cvv", "123");
    }

    public static Map<String, String> validUpiDetails() {
        return Map.of("vpa", "customer@okaxis");
    }

    public static Map<String, String> validWalletDetails() {
        return Map.of("walletId", "wallet-123");
    }
}
