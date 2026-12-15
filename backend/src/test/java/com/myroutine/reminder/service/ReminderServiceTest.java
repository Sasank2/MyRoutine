package com.myroutine.reminder.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import com.myroutine.reminder.dto.ReminderRequest;
import com.myroutine.reminder.entity.Reminder;
import com.myroutine.reminder.enums.ReminderRecurrence;
import com.myroutine.reminder.enums.ReminderType;
import com.myroutine.reminder.repository.ReminderRepository;
import com.myroutine.user.entity.FitnessProfile;
import com.myroutine.user.entity.User;
import com.myroutine.user.repository.FitnessProfileRepository;

class ReminderServiceTest {
    @Test
    void usesUsersProfileTimeZoneForNextDailyReminder() {
        ReminderRepository reminders = mock(ReminderRepository.class);
        FitnessProfileRepository profiles = mock(FitnessProfileRepository.class);
        User user = mock(User.class);
        when(user.getId()).thenReturn(22L);
        FitnessProfile profile = new FitnessProfile(user);
        profile.setTimeZone("America/Los_Angeles");
        when(profiles.findByUserId(22L)).thenReturn(Optional.of(profile));
        when(reminders.save(any(Reminder.class))).thenAnswer(call -> call.getArgument(0));

        ReminderRequest request = new ReminderRequest("Drink water", null, ReminderType.WATER,
                ReminderRecurrence.DAILY, LocalTime.MAX, null, java.util.Set.of(), true);
        Reminder result = new ReminderService(reminders, profiles, mock(ApplicationEventPublisher.class))
                .create(user, request);

        assertEquals("America/Los_Angeles", result.getTimeZone());
        assertNotNull(result.getNextFireAt());
    }
}
