package com.myroutine.reminder.dto;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

import com.myroutine.reminder.enums.ReminderRecurrence;
import com.myroutine.reminder.enums.ReminderType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReminderRequest(@NotBlank @Size(max = 100) String title,
        @Size(max = 1000) String message,
        @NotNull ReminderType type,
        @NotNull ReminderRecurrence recurrence,
        @NotNull LocalTime localTime,
        LocalDate oneTimeDate,
        @NotNull Set<DayOfWeek> weekdays,
        Boolean enabled) {
}
