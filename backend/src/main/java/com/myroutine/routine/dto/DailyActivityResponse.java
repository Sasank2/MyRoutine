package com.myroutine.routine.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.myroutine.routine.entity.DailyActivity;

public record DailyActivityResponse(LocalDate date, LocalTime wakeUpTime, LocalTime bedtime,
        Long sleepDurationMinutes, BigDecimal productivityHours, String notes,
        List<ProductivitySessionResponse> productivitySessions) {
    public static DailyActivityResponse from(DailyActivity activity) {
        Long sleep = null;
        if (activity.getWakeUpTime() != null && activity.getBedtime() != null) {
            // Sleep runs from bedtime through wake-up, crossing midnight in the usual case.
            Duration duration = Duration.between(activity.getBedtime(), activity.getWakeUpTime());
            if (duration.isNegative()) duration = duration.plusDays(1);
            sleep = duration.toMinutes();
        }
        long totalSeconds = activity.getProductivitySessions().stream()
                .mapToLong(s -> Duration.between(s.getStartedAt(), s.getEndedAt()).toSeconds()).sum();
        BigDecimal hours = BigDecimal.valueOf(totalSeconds).divide(BigDecimal.valueOf(3600), 2, RoundingMode.HALF_UP);
        return new DailyActivityResponse(activity.getActivityDate(), activity.getWakeUpTime(), activity.getBedtime(),
                sleep, hours, activity.getNotes(), activity.getProductivitySessions().stream()
                        .map(ProductivitySessionResponse::from).toList());
    }
}
