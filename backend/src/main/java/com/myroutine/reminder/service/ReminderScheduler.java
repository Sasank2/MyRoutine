package com.myroutine.reminder.service;

import java.time.Instant;

import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
public class ReminderScheduler {
    private final ReminderService reminderService;

    public ReminderScheduler(ReminderService reminderService) { this.reminderService = reminderService; }

    @Scheduled(fixedDelayString = "${reminders.poll-delay-ms:60000}")
    public void publishDueReminders() { reminderService.dispatchDue(Instant.now()); }
}
