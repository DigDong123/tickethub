package com.tickethub.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public record Event(
        Long id,
        String title,
        EventCategory category,
        String city,
        LocalDateTime startsAt,
        int capacity,
        int seatsSold,
        BigDecimal price
) {
    public Event {                                    // compact constructor
        Objects.requireNonNull(title, "title is required");
        Objects.requireNonNull(category, "category is required");
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        if (seatsSold < 0 || seatsSold > capacity) {
            throw new IllegalArgumentException("seatsSold must be between 0 and capacity");
        }
    }
    public int seatsLeft() {
        return capacity - seatsSold;
    }

    public boolean isSoldOut() {
        return seatsLeft() == 0;
    }


}
