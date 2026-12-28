package com.explorelanka.backend;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import java.time.LocalDate;
import java.util.Map;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class WorkflowIntegrationTest {
    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper json;

    @Test
    void touristAndManagerCompleteBookingWorkflow() throws Exception {
        String request = json.writeValueAsString(Map.of("packageId", 1, "bookingDate",
                LocalDate.now().plusDays(10).toString(), "numberOfPeople", 2, "specialRequests", "Anniversary trip",
                "customization", Map.of("hotelPreference", "Eco lodge")));
        String created = mvc
                .perform(post("/api/bookings").with(user("tourist@explorelanka.demo").authorities(() -> "TOURIST"))
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.customization.hotelPreference").value("Eco lodge")).andReturn().getResponse()
                .getContentAsString();
        long id = json.readTree(created).get("bookingId").asLong();
        mvc.perform(get("/api/bookings/" + id).with(user("other@example.com").authorities(() -> "TOURIST")))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/bookings/" + id).with(user("tourist@explorelanka.demo").authorities(() -> "TOURIST"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(request.replace("Anniversary trip", "Vegetarian meals"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.specialRequests").value("Vegetarian meals"));
        mvc.perform(patch("/api/bookings/" + id + "/status")
                .with(user("booking@explorelanka.demo").authorities(() -> "BOOKING_MANAGER"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"APPROVED\"}"))
                .andExpect(status().isOk());
        mvc.perform(put("/api/bookings/" + id).with(user("tourist@explorelanka.demo").authorities(() -> "TOURIST"))
                .contentType(MediaType.APPLICATION_JSON).content(request)).andExpect(status().isBadRequest());
        mvc.perform(patch("/api/bookings/" + id + "/status")
                .with(user("tourist@explorelanka.demo").authorities(() -> "TOURIST"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"CANCELLED\"}"))
                .andExpect(status().isOk());
        mvc.perform(delete("/api/bookings/" + id)
                .with(user("booking@explorelanka.demo").authorities(() -> "BOOKING_MANAGER")))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/bookings/" + id).with(user("tourist@explorelanka.demo").authorities(() -> "TOURIST")))
                .andExpect(status().isNotFound());
    }

    @Test
    void destinationCrudAndPackageFiltering() throws Exception {
        String body = "{\"name\":\"Test Bay\",\"location\":\"South\",\"description\":\"A quiet bay\",\"category\":\"Beach\",\"availability\":true}";
        String created = mvc
                .perform(post("/api/destinations")
                        .with(user("tourism@explorelanka.demo").authorities(() -> "TOURISM_OPERATION_MANAGER"))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id = json.readTree(created).get("destinationId").asLong();
        mvc.perform(put("/api/destinations/" + id)
                .with(user("tourism@explorelanka.demo").authorities(() -> "TOURISM_OPERATION_MANAGER"))
                .contentType(MediaType.APPLICATION_JSON).content(body.replace("Test Bay", "Updated Bay")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Updated Bay"));
        mvc.perform(get("/api/destinations/" + id)).andExpect(status().isOk());
        mvc.perform(delete("/api/destinations/" + id)
                .with(user("tourism@explorelanka.demo").authorities(() -> "TOURISM_OPERATION_MANAGER")))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/packages").param("q", "ella").param("maxPrice", "40000").param("maxDuration", "4")
                .param("category", "Nature")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].destination.name").value("Ella"));
    }

    @Test
    void eventRegistrationCannotBeDuplicatedAndCanBeCancelled() throws Exception {
        mvc.perform(
                post("/api/event-registrations/1").with(user("tourist@explorelanka.demo").authorities(() -> "TOURIST")))
                .andExpect(status().isOk());
        mvc.perform(
                post("/api/event-registrations/1").with(user("tourist@explorelanka.demo").authorities(() -> "TOURIST")))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/dashboard").with(user("event@explorelanka.demo").authorities(() -> "EVENT_MANAGER")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.cards.Participants").value(1));
        mvc.perform(delete("/api/event-registrations/1")
                .with(user("tourist@explorelanka.demo").authorities(() -> "TOURIST"))).andExpect(status().isOk());
    }
}
