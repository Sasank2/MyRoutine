package com.myroutine.workout.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record WorkoutExerciseRequest(@NotBlank @Size(max = 120) String exerciseName,
        @Size(max = 2000) String notes,
        @Positive Integer cardioDurationSeconds,
        @Positive BigDecimal cardioDistanceMeters,
        @NotNull List<@Valid ExerciseSetRequest> sets) {
}
