package com.myroutine.workout.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record ExerciseSetRequest(@Positive Integer repetitions,
        @PositiveOrZero BigDecimal weightKg,
        @PositiveOrZero Integer restDurationSeconds) {
}
