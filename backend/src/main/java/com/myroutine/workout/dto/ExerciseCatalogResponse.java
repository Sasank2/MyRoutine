package com.myroutine.workout.dto;
import com.myroutine.workout.entity.ExerciseCatalogEntry;import com.myroutine.workout.enums.MuscleGroup;
public record ExerciseCatalogResponse(Long id,String name,MuscleGroup muscleGroup,String equipment,boolean custom,boolean cardio){public static ExerciseCatalogResponse from(ExerciseCatalogEntry e){return new ExerciseCatalogResponse(e.getId(),e.getName(),e.getMuscleGroup(),e.getEquipment(),e.getOwner()!=null,e.isCardio());}}
