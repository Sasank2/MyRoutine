package com.myroutine.routine.dto;

import java.time.Instant;

import com.myroutine.routine.entity.ProductivitySession;

public record ProductivitySessionResponse(Long id, Instant startedAt, Instant endedAt,
        String description, long durationSeconds) {
    public static ProductivitySessionResponse from(ProductivitySession s) {
        return new ProductivitySessionResponse(s.getId(), s.getStartedAt(), s.getEndedAt(), s.getDescription(),
                java.time.Duration.between(s.getStartedAt(), s.getEndedAt()).toSeconds());
    }
}
