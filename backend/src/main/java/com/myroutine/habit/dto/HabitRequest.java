package com.myroutine.habit.dto;

import java.time.DayOfWeek;
import java.util.Set;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record HabitRequest(@NotBlank @Size(max = 100) String name,
        @Size(max = 1000) String description,
        @NotNull Boolean dailySchedule,
        @NotNull Set<DayOfWeek> scheduledDays,
        Boolean active) {
}
