package com.myroutine.reminder.event;

public record ReminderDueEvent(Long reminderId, Long userId, String title, String message,
        String category, String timeZone, java.time.Instant scheduledAt) {
}
