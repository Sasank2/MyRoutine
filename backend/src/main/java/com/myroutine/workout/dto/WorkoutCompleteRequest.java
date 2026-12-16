package com.myroutine.workout.dto;
import java.time.OffsetDateTime;import jakarta.validation.constraints.NotNull;
public record WorkoutCompleteRequest(@NotNull OffsetDateTime endedAt,@NotNull Long version){}
