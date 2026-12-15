package com.myroutine.routine.dto;

import java.time.OffsetDateTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductivitySessionRequest(@NotNull OffsetDateTime startedAt,
        @NotNull OffsetDateTime endedAt, @Size(max = 300) String description) {
}
