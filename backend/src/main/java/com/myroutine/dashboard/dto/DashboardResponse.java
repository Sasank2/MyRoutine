package com.myroutine.dashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import com.myroutine.reminder.dto.ReminderResponse;
import com.myroutine.workout.enums.MuscleGroup;

public record DashboardResponse(LocalDate date, LocalTime wakeUpTime, Long sleepDurationMinutes,
        BigDecimal currentWeightKg, BigDecimal caloriesConsumed, BigDecimal caloriesRemaining,
        BigDecimal proteinConsumedGrams, BigDecimal proteinRemainingGrams,
        BigDecimal waterConsumedMl, BigDecimal waterRemainingMl,
        int workoutCount, long workoutDurationSeconds, Set<MuscleGroup> muscleGroups,
        List<String> completedHabits, List<String> pendingHabits,
        BigDecimal productivityHours, String dailyNotes, List<ReminderResponse> upcomingReminders) {
}
