package com.myroutine.workout.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import com.myroutine.workout.entity.WorkoutSession;
import com.myroutine.workout.enums.MuscleGroup;
import com.myroutine.workout.enums.WorkoutStatus;

public record WorkoutResponse(Long id, LocalDate workoutDate, Instant startedAt, Instant endedAt,
        Long durationSeconds, String notes, Set<MuscleGroup> muscleGroups,
        List<WorkoutExerciseResponse> exercises, WorkoutStatus status, Long version) {
    public static WorkoutResponse from(WorkoutSession workout) {
        Long duration = workout.getStartedAt() == null || workout.getEndedAt() == null ? null
                : java.time.Duration.between(workout.getStartedAt(), workout.getEndedAt()).toSeconds();
        return new WorkoutResponse(workout.getId(), workout.getWorkoutDate(), workout.getStartedAt(),
                workout.getEndedAt(), duration, workout.getNotes(), Set.copyOf(workout.getMuscleGroups()),
                workout.getExercises().stream().map(WorkoutExerciseResponse::from).toList(), workout.getStatus(), workout.getVersion());
    }
}
