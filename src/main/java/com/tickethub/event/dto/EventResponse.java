package com.tickethub.event.dto;

import com.tickethub.event.Event;
import com.tickethub.event.EventCategory;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EventResponse(
        Long id,
        String title,
        EventCategory category,
        String city,
        LocalDateTime startsAt,
        BigDecimal price,
        int seatsLeft,
        boolean soldOut
) {

    public static EventResponse from(Event event) {
        return new EventResponse(
                event.id(), event.title(), event.category(), event.city(),
                event.startsAt(), event.price(), event.seatsLeft(), event.isSoldOut());
    }
}
