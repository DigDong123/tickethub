package com.tickethub.event;

import com.tickethub.event.exceptions.DuplicateEventException;
import com.tickethub.event.exceptions.EventNotFoundException;
import jdk.jfr.Description;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class EventServiceTest {

    @Mock
    EventRepository repository;

    @InjectMocks
    EventService service;


    private Event event(Long id, EventCategory category, LocalDateTime startsAt) {
        return new Event(id, "Test event", category, "Rabat", startsAt, 100, 0, BigDecimal.TEN);
    }

    @Test
    void findAllReturnsEventsSortedByDate() {
        Event later = event(1L, EventCategory.CONCERT, LocalDateTime.of(2027, 5, 1, 20, 0));
        Event sooner = event(2L, EventCategory.SPORT, LocalDateTime.of(2027, 1, 1, 20, 0));

        when(repository.findAll()).thenReturn(List.of(later, sooner));

        List<Event> result = service.findAll(null);

        assertThat(result).containsExactly(sooner, later);
    }

    @Test
    void findAllFiltersByCategory() {
        Event concert = event(1L, EventCategory.CONCERT, LocalDateTime.of(2027, 5, 1, 20, 0));
        Event match = event(2L, EventCategory.SPORT, LocalDateTime.of(2027, 1, 1, 20, 0));
        when(repository.findAll()).thenReturn(List.of(concert, match));

        List<Event> result = service.findAll(EventCategory.SPORT);

        assertThat(result).containsExactly(match);
    }

    @Test
    void findByIdReturnsEventWhenItExists() {
        // mock
        Event concert = event(1L, EventCategory.CONCERT, LocalDateTime.of(2027, 5, 1, 20, 0));
        when(repository.findById(1L)).thenReturn(Optional.of(concert));

        // check
        Event result = service.findById(1L);
        assertThat(result).isEqualTo(concert);

        verify(repository).findById(1L);
    }

    @Test
    @Description("throws if event is missing")
    void findByIdThrowsWhenEventIsMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(EventNotFoundException.class)
                .hasMessage("Event 99 not found");
    }


    @Test
    void createSavesNewEvent() {
        Event newEvent = event(null, EventCategory.THEATRE, LocalDateTime.of(2027, 4, 1, 20, 0));
        Event saved = event(10L, EventCategory.THEATRE, LocalDateTime.of(2027, 4, 1, 20, 0));

        when(repository.findAll()).thenReturn(List.of());
        when(repository.save(newEvent)).thenReturn(saved);


        Event result = service.create(newEvent);

        assertThat(result.id()).isEqualTo(10L);
        verify(repository).save(newEvent);
    }


    @Test
    void createRejectsDuplicateTitleAndDate() {
        LocalDateTime date = LocalDateTime.of(2027, 4, 1, 20, 0);
        Event existing = event(1L, EventCategory.THEATRE, date);
        Event duplicate = event(null, EventCategory.THEATRE, date);
        when(repository.findAll()).thenReturn(List.of(existing));

        assertThatThrownBy(() -> service.create(duplicate))
                .isInstanceOf(DuplicateEventException.class);

        verify(repository, never()).save(any(Event.class));
    }






}
