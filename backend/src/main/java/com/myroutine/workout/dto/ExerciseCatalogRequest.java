package com.myroutine.workout.dto;
import com.myroutine.workout.enums.MuscleGroup;import jakarta.validation.constraints.*;
public record ExerciseCatalogRequest(@NotBlank @Size(max=120) String name,@NotNull MuscleGroup muscleGroup,@Size(max=40) String equipment,boolean cardio){}
