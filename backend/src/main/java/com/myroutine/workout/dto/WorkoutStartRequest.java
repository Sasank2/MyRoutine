package com.myroutine.workout.dto;
import java.time.LocalDate;import java.time.OffsetDateTime;
import jakarta.validation.constraints.NotNull;
public record WorkoutStartRequest(@NotNull LocalDate workoutDate,@NotNull OffsetDateTime startedAt,String timeZone){}
