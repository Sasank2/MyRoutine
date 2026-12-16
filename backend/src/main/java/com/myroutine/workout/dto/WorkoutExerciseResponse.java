package com.myroutine.workout.dto;

import java.math.BigDecimal;
import java.util.List;

import com.myroutine.workout.entity.WorkoutExercise;

public record WorkoutExerciseResponse(Long id, Long exerciseId, String exerciseName, String notes,
        Integer cardioDurationSeconds, BigDecimal cardioDistanceMeters, List<ExerciseSetResponse> sets) {
    public static WorkoutExerciseResponse from(WorkoutExercise e) {
        return new WorkoutExerciseResponse(e.getId(), e.getExerciseCatalogId(), e.getExerciseName(), e.getNotes(), e.getCardioDurationSeconds(),
                e.getCardioDistanceMeters(), e.getSets().stream().map(ExerciseSetResponse::from).toList());
    }
}
