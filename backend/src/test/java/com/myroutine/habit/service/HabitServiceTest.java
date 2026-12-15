package com.myroutine.habit.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.DayOfWeek;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.myroutine.habit.dto.HabitRequest;
import com.myroutine.habit.entity.Habit;
import com.myroutine.habit.repository.HabitCompletionRepository;
import com.myroutine.habit.repository.HabitRepository;
import com.myroutine.user.entity.User;
import com.myroutine.user.repository.FitnessProfileRepository;

class HabitServiceTest {
    @Test
    void storesASelectedDaySchedule() {
        HabitRepository habits = mock(HabitRepository.class);
        when(habits.save(any(Habit.class))).thenAnswer(call -> call.getArgument(0));
        var request = new HabitRequest("Read", null, false, Set.of(DayOfWeek.MONDAY, DayOfWeek.FRIDAY), true);

        Habit created = new HabitService(habits, mock(HabitCompletionRepository.class),
                mock(FitnessProfileRepository.class)).create(mock(User.class), request);

        assertEquals(Set.of(DayOfWeek.MONDAY, DayOfWeek.FRIDAY), created.getScheduledDays());
    }

    @Test
    void selectedDayScheduleRequiresAtLeastOneDay() {
        var service = new HabitService(mock(HabitRepository.class), mock(HabitCompletionRepository.class),
                mock(FitnessProfileRepository.class));
        assertThrows(IllegalArgumentException.class, () -> service.create(mock(User.class),
                new HabitRequest("Read", null, false, Set.of(), true)));
    }
}
