package com.myroutine.user.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Base64;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class UserControllerIntegrationTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void registrationDoesNotExposeHashAndProtectedRoutesRequireAuthentication() throws Exception {
        String email = newEmail();
        mvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON)
                        .content(registration(email)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.email").value(email));

        mvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("Unauthorized"));

        mvc.perform(get("/api/v1/users/me").header("Authorization", basic(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void userCannotModifyAnotherAccountsWeightEntry() throws Exception {
        String owner = newEmail();
        String other = newEmail();
        registerAndGetId(owner);
        registerAndGetId(other);

        MvcResult result = mvc.perform(post("/api/v1/weight-entries")
                        .header("Authorization", basic(other))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"date\":\"" + LocalDate.now() + "\",\"weight\":70,\"unit\":\"KG\"}"))
                .andExpect(status().isCreated()).andReturn();
        Number entryId = JsonPath.read(result.getResponse().getContentAsString(), "$.id");

        mvc.perform(put("/api/v1/weight-entries/" + entryId.longValue())
                        .header("Authorization", basic(owner))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"date\":\"" + LocalDate.now() + "\",\"weight\":65,\"unit\":\"KG\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void openApiDocumentsBasicAuthentication() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.basicAuth.scheme").value("basic"));
    }

    @Test
    void dashboardReturnsAnEmptyDayForANewAccount() throws Exception {
        String email = newEmail();
        registerAndGetId(email);

        mvc.perform(get("/api/v1/dashboard?date=" + LocalDate.now())
                        .header("Authorization", basic(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.workoutCount").value(0))
                .andExpect(jsonPath("$.completedHabits").isArray())
                .andExpect(jsonPath("$.pendingHabits").isArray());
    }

    private long registerAndGetId(String email) throws Exception {
        MvcResult result = mvc.perform(post("/api/v1/users").contentType(MediaType.APPLICATION_JSON)
                        .content(registration(email)))
                .andExpect(status().isCreated()).andReturn();
        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    private String registration(String email) {
        return "{\"firstName\":\"Test\",\"lastName\":\"User\",\"email\":\"" + email
                + "\",\"password\":\"test-password-long\"}";
    }

    private String newEmail() { return "user-" + UUID.randomUUID() + "@example.com"; }

    private String basic(String email) {
        String token = Base64.getEncoder().encodeToString((email + ":test-password-long")
                .getBytes(StandardCharsets.UTF_8));
        return "Basic " + token;
    }
}
