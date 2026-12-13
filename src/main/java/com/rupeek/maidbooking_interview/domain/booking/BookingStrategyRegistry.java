package com.rupeek.maidbooking_interview.domain.booking;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class BookingStrategyRegistry {
    private final Map<BookingType, BookingStrategy> map;

    public BookingStrategyRegistry(List<BookingStrategy> strategies) {
        this.map = strategies.stream().collect(Collectors.toMap(BookingStrategy::supports, Function.identity()));
    }

    public BookingStrategy forType(BookingType type) {
        if (!map.containsKey(type)) {
            throw new IllegalArgumentException("Unsupported booking type: " + type);
        }

        return map.get(type);
    }
}
