package com.myroutine.routine.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

import com.myroutine.routine.entity.DailyActivity;

class DailyActivityResponseTest {
    @Test
    void calculatesSleepFromBedtimeToWakeAcrossMidnight() {
        DailyActivity activity = new DailyActivity(null, LocalDate.of(2026, 12, 15));
        activity.setBedtime(LocalTime.of(22, 30));
        activity.setWakeUpTime(LocalTime.of(6, 15));

        DailyActivityResponse response = DailyActivityResponse.from(activity);

        assertEquals(465L, response.sleepDurationMinutes());
    }

    @Test
    void leavesSleepMissingWhenEitherTimeIsMissing() {
        DailyActivity activity = new DailyActivity(null, LocalDate.of(2026, 12, 15));
        activity.setWakeUpTime(LocalTime.of(6, 15));

        DailyActivityResponse response = DailyActivityResponse.from(activity);

        assertEquals(null, response.sleepDurationMinutes());
    }
}
