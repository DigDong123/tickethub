package com.tickethub.event.dto;

import com.tickethub.event.Event;
import com.tickethub.event.EventCategory;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreateEventRequest(
        @NotBlank @Size(max = 120)
        String title,

        @NotNull
        EventCategory category,

        @NotBlank @Size(max = 80)
        String city,

        @NotNull
        @Future LocalDateTime startsAt,

        @Positive
        @Max(100_000)
        int capacity,

        @NotNull
        @DecimalMin("0.00")
        @Digits(integer = 6, fraction = 2) BigDecimal price
) {

    public Event toEvent() {
        return new Event(null, title, category, city, startsAt, capacity, 0, price);

    }
}
