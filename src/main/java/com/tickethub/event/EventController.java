package com.tickethub.event;

import com.tickethub.event.dto.EventResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {
    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }


    @GetMapping
    public List<EventResponse> list(@RequestParam(required = false) EventCategory category) {
        return service.findAll(category).stream()
                .map(EventResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public EventResponse get(@PathVariable Long id) {
        return EventResponse.from(service.findById(id));
    }
}
