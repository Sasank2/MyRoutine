package com.myroutine.user.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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

    @Test
    void onboardingAnalyticsAndNotificationPreferencesUsePersistedProfile() throws Exception {
        String email=newEmail();registerAndGetId(email);String auth=basic(email);
        mvc.perform(put("/api/v1/onboarding").header("Authorization",auth).contentType(MediaType.APPLICATION_JSON)
                .content("{\"firstName\":\"Test\",\"lastName\":\"Person\",\"dailyCalorieTarget\":2100,\"dailyWaterTargetMl\":2400,\"timeZone\":\"America/Los_Angeles\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.completed").value(true)).andExpect(jsonPath("$.timeZone").value("America/Los_Angeles"));
        mvc.perform(get("/api/v1/analytics/weight?startDate=2026-12-01&endDate=2026-12-07").header("Authorization",auth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.series").isArray()).andExpect(jsonPath("$.timeZone").value("America/Los_Angeles"));
        mvc.perform(put("/api/v1/notification-preferences").header("Authorization",auth).contentType(MediaType.APPLICATION_JSON)
                .content("{\"inAppEnabled\":true,\"browserEnabled\":true,\"emailEnabled\":true,\"workoutReminders\":true,\"mealReminders\":true,\"waterReminders\":true,\"weightReminders\":true,\"habitReminders\":true}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.capabilities.inApp").value(true)).andExpect(jsonPath("$.capabilities.email").value(false)).andExpect(jsonPath("$.emailEnabled").value(false));
        mvc.perform(get("/api/v1/notifications/unread-count").header("Authorization",auth)).andExpect(status().isOk()).andExpect(jsonPath("$.count").value(0));
    }

    @Test
    void activeWorkoutCanSaveProgressAndComplete() throws Exception {
        String email=newEmail();registerAndGetId(email);String auth=basic(email);
        MvcResult started=mvc.perform(post("/api/v1/workouts/start").header("Authorization",auth).contentType(MediaType.APPLICATION_JSON)
                .content("{\"workoutDate\":\"2026-12-15\",\"startedAt\":\"2026-12-15T18:00:00Z\",\"timeZone\":\"UTC\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("IN_PROGRESS")).andReturn();
        Number id=JsonPath.read(started.getResponse().getContentAsString(),"$.id");
        mvc.perform(patch("/api/v1/workouts/"+id+"/progress").header("Authorization",auth).contentType(MediaType.APPLICATION_JSON)
                .content("{\"version\":0,\"notes\":\"steady\",\"muscleGroups\":[\"CHEST\"],\"exercises\":[{\"exerciseName\":\"Push-up\",\"sets\":[{\"repetitions\":10,\"weightKg\":0,\"restDurationSeconds\":60}]}]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.version").value(1));
        mvc.perform(post("/api/v1/workouts/"+id+"/complete").header("Authorization",auth).contentType(MediaType.APPLICATION_JSON)
                .content("{\"version\":1,\"endedAt\":\"2026-12-15T19:00:00Z\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    void nutritionSupportsCopyDayAndSavedRecipes() throws Exception {
        String email=newEmail();registerAndGetId(email);String auth=basic(email);
        mvc.perform(post("/api/v1/food-entries").header("Authorization",auth).contentType(MediaType.APPLICATION_JSON)
                .content("{\"foodName\":\"Oats\",\"quantity\":1,\"quantityUnit\":\"cup\",\"calories\":150,\"proteinGrams\":5,\"carbohydratesGrams\":27,\"fatGrams\":3,\"fiberGrams\":4,\"mealType\":\"BREAKFAST\",\"consumedAt\":\"2026-12-01T12:00:00Z\"}"))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/v1/food-entries/copy-day").header("Authorization",auth).contentType(MediaType.APPLICATION_JSON)
                .content("{\"sourceDate\":\"2026-12-01\",\"targetDate\":\"2026-12-02\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.createdEntries.length()").value(1));
        mvc.perform(post("/api/v1/recipes").header("Authorization",auth).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Simple oats\",\"servings\":1,\"ingredients\":[{\"foodName\":\"Oats\",\"quantity\":1,\"quantityUnit\":\"cup\",\"calories\":150,\"proteinGrams\":5,\"carbohydratesGrams\":27,\"fatGrams\":3,\"fiberGrams\":4}]}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.nutrientsPerServing.calories").value(150));
    }

    @Test
    void analyticsAndCalendarReflectSavedTrackerEntries() throws Exception {
        String email=newEmail();registerAndGetId(email);String auth=basic(email);
        mvc.perform(put("/api/v1/onboarding").header("Authorization",auth).contentType(MediaType.APPLICATION_JSON)
                .content("{\"targetWeightKg\":65,\"dailyCalorieTarget\":2000,\"dailyWaterTargetMl\":2000,\"timeZone\":\"UTC\"}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/weight-entries").header("Authorization",auth).contentType(MediaType.APPLICATION_JSON)
                .content("{\"date\":\"2026-12-15\",\"weight\":70,\"unit\":\"KG\"}")).andExpect(status().isCreated());
        mvc.perform(post("/api/v1/water-entries").header("Authorization",auth).contentType(MediaType.APPLICATION_JSON)
                .content("{\"amount\":500,\"unit\":\"ML\",\"consumedAt\":\"2026-12-15T12:00:00Z\"}")).andExpect(status().isCreated());
        mvc.perform(get("/api/v1/analytics/weight?startDate=2026-12-15&endDate=2026-12-15").header("Authorization",auth))
                .andExpect(status().isOk()).andExpect(jsonPath("$.series[0].value").value(70.0));
        mvc.perform(get("/api/v1/calendar/events?startDate=2026-12-15&endDate=2026-12-15").header("Authorization",auth))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].type").value("WEIGHT"));
        mvc.perform(get("/api/v1/calendar/export.ics?startDate=2026-12-15&endDate=2026-12-15").header("Authorization",auth))
                .andExpect(status().isOk()).andExpect(content().contentTypeCompatibleWith(MediaType.parseMediaType("text/calendar")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("BEGIN:VEVENT")));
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
