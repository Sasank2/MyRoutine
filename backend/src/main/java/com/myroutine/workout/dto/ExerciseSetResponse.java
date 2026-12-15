package com.myroutine.workout.dto;

import java.math.BigDecimal;

import com.myroutine.workout.entity.ExerciseSet;

public record ExerciseSetResponse(Integer repetitions, BigDecimal weightKg, Integer restDurationSeconds) {
    public static ExerciseSetResponse from(ExerciseSet set) {
        return new ExerciseSetResponse(set.getRepetitions(), set.getWeightKg(), set.getRestDurationSeconds());
    }
}
