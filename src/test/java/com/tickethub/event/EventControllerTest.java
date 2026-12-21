package com.tickethub.event;

import com.tickethub.event.exceptions.EventNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
}