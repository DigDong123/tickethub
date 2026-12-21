package com.tickethub.event;

import com.sun.jdi.request.EventRequest;
import com.tickethub.event.dto.CreateEventRequest;
import com.tickethub.event.dto.EventResponse;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {
    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }


    @GetMapping
    public List<EventResponse> list(@Parameter(example = "CONCERT") @RequestParam(required = false) EventCategory category) {
        return service.findAll(category).stream()
                .map(EventResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public EventResponse get(@Parameter(example = "1") @PathVariable Long id) {
        return EventResponse.from(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<EventResponse> create(@RequestBody @Valid CreateEventRequest request) {
        Event created = service.create(request.toEvent());

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

       return ResponseEntity.created(location).body(EventResponse.from(created));
    }
}
