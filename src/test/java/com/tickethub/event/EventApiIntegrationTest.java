package com.tickethub.event;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EventApiIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void listsSeededEventsSortedByDate() throws Exception {
        mockMvc.perform(get("/api/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].title").value("Java Morocco Day"))
                .andExpect(jsonPath("$[1].title").value("Raja vs Wydad"))
                .andExpect(jsonPath("$[2].title").value("Gnaoua Festival Night"));
    }

    @Test
    void returnsSoldOutEventWithZeroSeatsLeft() throws Exception {
        mockMvc.perform(get("/api/events/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.seatsLeft").value(0))
                .andExpect(jsonPath("$.soldOut").value(true));
    }

    @Test
    void returns404ForUnknownEvent() throws Exception {
        mockMvc.perform(get("/api/events/99"))
                .andExpect(status().isNotFound());
    }
}