package com.myroutine.weight.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import com.myroutine.weight.entity.WeightEntry;

public record WeightEntryResponse(Long id, LocalDate date, BigDecimal weightKg,
        Instant createdAt, Instant updatedAt) {
    public static WeightEntryResponse from(WeightEntry entry) {
        return new WeightEntryResponse(entry.getId(), entry.getEntryDate(), entry.getWeightKg(),
                entry.getCreatedAt(), entry.getUpdatedAt());
    }
}
