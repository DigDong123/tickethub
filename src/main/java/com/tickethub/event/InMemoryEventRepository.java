package com.tickethub.event;

import jdk.jfr.Registered;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.HashMap;

@Repository
public class InMemoryEventRepository implements EventRepository {

    private final ConcurrentHashMap<Long, Event> events = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public InMemoryEventRepository() {
        save(new Event(null, "Gnaoua Festival Night", EventCategory.CONCERT, "Essaouira",
                       LocalDateTime.of(2027, 6, 20, 21, 0), 500, 120, new BigDecimal("250.00")));
        save(new Event(null, "Raja vs Wydad", EventCategory.SPORT, "Casablanca",
                       LocalDateTime.of(2027, 3, 14, 19, 0), 45000, 44000, new BigDecimal("100.00")));
        save(new Event(null, "Java Morocco Day", EventCategory.CONFERENCE, "Rabat",
                       LocalDateTime.of(2027, 2, 5, 9, 0), 300, 300, new BigDecimal("150.00")));
    }

    @Override
    public List<Event> findAll() {
        return List.copyOf( events.values());
    }

    @Override
    public Optional<Event> findById(Long id) {
        return Optional.ofNullable(events.get(id));
    }

    @Override
    public Event save(Event event) {
        Long id = event.id() != null ? event.id() : sequence.incrementAndGet();
        Event stored = new Event(id, event.title(), event.category(), event.city(),
                                 event.startsAt(), event.capacity(), event.seatsSold(), event.price());

        events.put(id, stored);
        return stored;

    }
}
