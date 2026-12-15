package com.myroutine.workout.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

import com.myroutine.workout.enums.MuscleGroup;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

public record WorkoutRequest(@NotNull @PastOrPresent LocalDate workoutDate,
        OffsetDateTime startedAt, OffsetDateTime endedAt,
        @Size(max = 1000) String notes,
        @NotNull Set<MuscleGroup> muscleGroups,
        @NotNull List<@Valid WorkoutExerciseRequest> exercises) {
}
