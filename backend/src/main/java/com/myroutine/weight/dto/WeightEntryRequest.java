package com.myroutine.weight.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.myroutine.user.enums.MeasurementUnit;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;

public record WeightEntryRequest(@NotNull @PastOrPresent LocalDate date,
        @NotNull @Positive BigDecimal weight,
        @NotNull MeasurementUnit unit) {
}
