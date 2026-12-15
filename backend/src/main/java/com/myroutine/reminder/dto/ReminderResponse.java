package com.myroutine.reminder.dto;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

import com.myroutine.reminder.entity.Reminder;
import com.myroutine.reminder.enums.ReminderRecurrence;
import com.myroutine.reminder.enums.ReminderType;

public record ReminderResponse(Long id, String title, String message, ReminderType type,
        ReminderRecurrence recurrence, LocalTime localTime, LocalDate oneTimeDate,
        Set<DayOfWeek> weekdays, String timeZone, boolean enabled, Instant nextFireAt) {
    public static ReminderResponse from(Reminder r) {
        return new ReminderResponse(r.getId(), r.getTitle(), r.getMessage(), r.getType(), r.getRecurrence(),
                r.getLocalTime(), r.getOneTimeDate(), Set.copyOf(r.getWeekdays()), r.getTimeZone(),
                r.isEnabled(), r.getNextFireAt());
    }
}
