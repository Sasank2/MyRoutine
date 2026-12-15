package com.myroutine.habit.dto;

import java.time.DayOfWeek;
import java.time.Instant;
import java.util.Set;

import com.myroutine.habit.entity.Habit;

public record HabitResponse(Long id, String name, String description, boolean dailySchedule,
        Set<DayOfWeek> scheduledDays, boolean active, Instant createdAt, Instant updatedAt) {
    public static HabitResponse from(Habit habit) {
        return new HabitResponse(habit.getId(), habit.getName(), habit.getDescription(), habit.isDailySchedule(),
                Set.copyOf(habit.getScheduledDays()), habit.isActive(), habit.getCreatedAt(), habit.getUpdatedAt());
    }
}
