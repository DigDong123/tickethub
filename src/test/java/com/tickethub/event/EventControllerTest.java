package com.tickethub.event;

import com.tickethub.event.exceptions.DuplicateEventException;
import com.tickethub.event.exceptions.EventNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EventController.class)
class EventControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    EventService service;

    private final Event concert = new Event(1L, "Gnaoua Night", EventCategory.CONCERT, "Essaouira",
                                            LocalDateTime.of(2027, 6, 20, 21, 0), 500, 500, new BigDecimal("250.00"));

    @Test
    void listReturnsEventsAsJson() throws Exception {
        when(service.findAll(null)).thenReturn(List.of(concert));

        mockMvc.perform(get("/api/events"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Gnaoua Night"))
                .andExpect(jsonPath("$[0].seatsLeft").value(0))
                .andExpect(jsonPath("$[0].soldOut").value(true));
    }

    @Test
    void listPassesCategoryToService() throws Exception {
        when(service.findAll(EventCategory.SPORT)).thenReturn(List.of());

        mockMvc.perform(get("/api/events").param("category", "SPORT"))
                .andExpect(status().isOk());

        verify(service).findAll(EventCategory.SPORT);
    }

    @Test
    void getReturns404WhenEventDoesNotExist() throws Exception {
        when(service.findById(99L)).thenThrow(new EventNotFoundException(99L));

        mockMvc.perform(get("/api/events/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void listReturns400ForUnknownCategory() throws Exception {
        mockMvc.perform(get("/api/events").param("category", "FOOD"))
                .andExpect(status().isBadRequest());
    }


    private static String json(String title, String startsAt, int capacity, String price) {
        return """
            {"title":%s,"category":"THEATRE","city":"Rabat",
             "startsAt":"%s","capacity":%d,"price":%s}
            """.formatted(title, startsAt, capacity, price);
    }
    private static final String VALID_JSON = json("\"Hamlet\"", "2027-04-01T20:00:00", 200, "120.00");


    @Test
    void getReturns404WithProblemDetail() throws Exception {
        when(service.findById(99L)).thenThrow(new EventNotFoundException(99L));

        mockMvc.perform(get("/api/events/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Event not found"))
                .andExpect(jsonPath("$.detail").value("Event 99 not found"));
    }
    @Test
    void listReturns400ListingAllowedCategories() throws Exception {
        mockMvc.perform(get("/api/events").param("category", "FOOD"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("Allowed")));
    }

    @Test
    void createReturns201WithLocation() throws Exception {
        Event saved = new Event(10L, "Hamlet", EventCategory.THEATRE, "Rabat",
                                LocalDateTime.of(2027, 4, 1, 20, 0), 200, 0, new BigDecimal("120.00"));
        when(service.create(any(Event.class))).thenReturn(saved);

        mockMvc.perform(post("/api/events")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(VALID_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/events/10")))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.seatsLeft").value(200));
    }

    @Test
    void createReturns409ForDuplicate() throws Exception {
        when(service.create(any(Event.class)))
                .thenThrow(new DuplicateEventException("Hamlet", LocalDateTime.of(2027, 4, 1, 20, 0)));

        mockMvc.perform(post("/api/events")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(VALID_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Duplicate event"));
    }

    static Stream<Arguments> invalidRequests() {
        return Stream.of(
                Arguments.of("title", json("\"\"", "2027-04-01T20:00:00", 200, "120.00")),
                Arguments.of("title", json("null", "2027-04-01T20:00:00", 200, "120.00")),
                Arguments.of("startsAt", json("\"Hamlet\"", "2020-01-01T20:00:00", 200, "120.00")),
                Arguments.of("capacity", json("\"Hamlet\"", "2027-04-01T20:00:00", 0, "120.00")),
                Arguments.of("price", json("\"Hamlet\"", "2027-04-01T20:00:00", 200, "-5"))
        );
    }

    @ParameterizedTest(name = "invalid {0} is rejected")
    @MethodSource("invalidRequests")
    void createReturns400ForInvalidField(String field, String body) throws Exception {
        mockMvc.perform(post("/api/events")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors." + field).exists());
    }
    @Test
    void createReturns400ForMalformedJson() throws Exception {
        mockMvc.perform(post("/api/events")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"title\":"))
                .andExpect(status().isBadRequest());
    }

}