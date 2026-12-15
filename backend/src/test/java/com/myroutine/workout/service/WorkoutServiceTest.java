package com.myroutine.workout.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.myroutine.user.entity.User;
import com.myroutine.workout.dto.ExerciseSetRequest;
import com.myroutine.workout.dto.WorkoutExerciseRequest;
import com.myroutine.workout.dto.WorkoutRequest;
import com.myroutine.workout.enums.MuscleGroup;
import com.myroutine.workout.entity.WorkoutSession;
import com.myroutine.workout.repository.WorkoutSessionRepository;

class WorkoutServiceTest {
    @Test
    void createsWorkoutWithMultipleMuscleGroupsAndSets() {
        WorkoutSessionRepository repository = mock(WorkoutSessionRepository.class);
        when(repository.save(any(WorkoutSession.class))).thenAnswer(call -> call.getArgument(0));
        var exercise = new WorkoutExerciseRequest("Bench press", null, null, null,
                List.of(new ExerciseSetRequest(10, new BigDecimal("40"), 60),
                        new ExerciseSetRequest(8, new BigDecimal("45"), 90)));
        var request = new WorkoutRequest(LocalDate.of(2026, 1, 5),
                OffsetDateTime.parse("2026-01-05T10:00:00-08:00"),
                OffsetDateTime.parse("2026-01-05T11:00:00-08:00"), null,
                Set.of(MuscleGroup.CHEST, MuscleGroup.TRICEPS), List.of(exercise));

        WorkoutSession created = new WorkoutService(repository).create(mock(User.class), request);

        assertEquals(2, created.getMuscleGroups().size());
        assertEquals(2, created.getExercises().getFirst().getSets().size());
        assertEquals(new BigDecimal("45"), created.getExercises().getFirst().getSets().get(1).getWeightKg());
    }
}
