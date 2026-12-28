package com.explorelanka.backend;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class ApiIntegrationTest {
    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper mapper;
    @Test
    void catalogIsPublic() throws Exception {
        mvc.perform(get("/api/packages")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].destination.name").exists());
    }
    @Test
    void anonymousCannotCreateDestination() throws Exception {
        mvc.perform(post("/api/destinations").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }
    @Test
    @WithMockUser(authorities = "TOURIST")
    void touristCannotModifyCatalog() throws Exception {
        mvc.perform(post("/api/destinations").contentType(MediaType.APPLICATION_JSON).content(
                "{\"name\":\"Test\",\"location\":\"Kandy\",\"description\":\"Test description\",\"category\":\"Nature\",\"availability\":true}"))
                .andExpect(status().isForbidden());
    }
    @Test
    @WithMockUser(authorities = "TOURISM_OPERATION_MANAGER")
    void validationReturnsReadableError() throws Exception {
        mvc.perform(post("/api/destinations").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message", containsString("name")));
    }
    @Test
    void invalidJwtDoesNotBecomeServerError() throws Exception {
        mvc.perform(get("/api/me").header("Authorization", "Bearer invalid")).andExpect(status().isUnauthorized());
    }
    @Test
    void loginReturnsUsableJwtAndNeverExposesPassword() throws Exception {
        String body = mvc
                .perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"tourist@explorelanka.demo\",\"password\":\"Explore123!\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String token = mapper.readTree(body).get("token").asText();
        mvc.perform(get("/api/me").header("Authorization", "Bearer " + token)).andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("tourist@explorelanka.demo"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }
    @Test
    @WithMockUser(authorities = "MARKETING_MANAGER")
    void invalidOfferDatesRejectedOnCreate() throws Exception {
        mvc.perform(post("/api/offers").contentType(MediaType.APPLICATION_JSON).content(
                "{\"title\":\"Bad dates\",\"description\":\"Test\",\"discountPercentage\":10,\"startDate\":\"2030-02-01\",\"endDate\":\"2030-01-01\",\"packageId\":1}"))
                .andExpect(status().isBadRequest());
    }
}
