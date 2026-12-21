package com.tickethub.event.dto;

import com.tickethub.event.Event;
import com.tickethub.event.EventCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreateEventRequest(
        @Schema(example = "Hamlet")
        @NotBlank @Size(max = 120)
        String title,

        @Schema(example = "THEATRE")
        @NotNull
        EventCategory category,

        @Schema(example = "Rabat")
        @NotBlank @Size(max = 80)
        String city,

        @Schema(example = "2027-04-01T20:00:00")
        @NotNull
        @Future LocalDateTime startsAt,

        @Schema(example = "200")
        @Positive
        @Max(100_000)
        int capacity,

        @Schema(example = "120.00")
        @NotNull
        @DecimalMin("0.00")
        @Digits(integer = 6, fraction = 2) BigDecimal price
) {

    public Event toEvent() {
        return new Event(null, title, category, city, startsAt, capacity, 0, price);
    }
}
