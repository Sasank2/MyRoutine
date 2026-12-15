package com.myroutine.water.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import com.myroutine.water.enums.WaterUnit;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record WaterEntryRequest(@NotNull @Positive BigDecimal amount, @NotNull WaterUnit unit,
        @NotNull OffsetDateTime consumedAt) {
}
