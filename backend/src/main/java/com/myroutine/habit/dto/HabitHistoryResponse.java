package com.myroutine.habit.dto;

import java.time.LocalDate;
import java.util.List;

public record HabitHistoryResponse(Long habitId, LocalDate startDate, LocalDate endDate,
        List<LocalDate> completedDates, int currentStreak, int longestStreak,
        double completionPercentage) {
}
