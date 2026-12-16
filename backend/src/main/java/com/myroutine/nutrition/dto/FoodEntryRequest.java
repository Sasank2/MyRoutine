package com.myroutine.nutrition.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import com.myroutine.nutrition.enums.MealType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record FoodEntryRequest(@NotBlank @Size(max = 120) String foodName,
        @NotNull @Positive BigDecimal quantity,
        @NotBlank @Size(max = 32) String quantityUnit,
        @NotNull @PositiveOrZero BigDecimal calories,
        @PositiveOrZero BigDecimal proteinGrams,
        @PositiveOrZero BigDecimal carbohydratesGrams,
        @PositiveOrZero BigDecimal fatGrams,
        @PositiveOrZero BigDecimal fiberGrams,
        @jakarta.validation.constraints.Size(max=120) String providerFoodId,
        @jakarta.validation.constraints.Size(max=24) String foodSource,
        @NotNull MealType mealType,
        @NotNull OffsetDateTime consumedAt) {
}
