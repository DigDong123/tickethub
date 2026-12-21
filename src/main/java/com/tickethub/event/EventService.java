package com.tickethub.event;


import com.tickethub.event.exceptions.EventNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class EventService {

    private final EventRepository repository;

    public EventService(EventRepository repository) {
        this.repository = repository;
    }


    public List<Event> findAll(EventCategory category) {
      return   repository.findAll().stream()
                .filter(event -> category == null || event.category() == category)
                .sorted(Comparator.comparing(Event::startsAt)).toList();

    }

    public Event findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EventNotFoundException(id));
    }

}
