package com.tickethub.event;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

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

    @Test
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
    void createdEventCanBeFetched() throws Exception {
        String body = """
            {"title":"Hamlet","category":"THEATRE","city":"Rabat",
             "startsAt":"2027-04-01T20:00:00","capacity":200,"price":120.00}
            """;

        String location = mockMvc.perform(post("/api/events")
                                                  .contentType(MediaType.APPLICATION_JSON)
                                                  .content(body))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getHeader("Location");

        assert location != null;
        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Hamlet"))
                .andExpect(jsonPath("$.seatsLeft").value(200));
    }

}