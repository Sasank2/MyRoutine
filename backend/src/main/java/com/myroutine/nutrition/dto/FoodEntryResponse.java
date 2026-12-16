package com.myroutine.nutrition.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.myroutine.nutrition.entity.FoodEntry;
import com.myroutine.nutrition.enums.MealType;

public record FoodEntryResponse(Long id, String foodName, BigDecimal quantity, String quantityUnit,
        BigDecimal calories, BigDecimal proteinGrams, BigDecimal carbohydratesGrams,
        BigDecimal fatGrams, BigDecimal fiberGrams, String providerFoodId, String foodSource, MealType mealType, Instant consumedAt) {
    public static FoodEntryResponse from(FoodEntry e) {
        return new FoodEntryResponse(e.getId(), e.getFoodName(), e.getQuantity(), e.getQuantityUnit(),
                e.getCalories(), e.getProteinGrams(), e.getCarbohydratesGrams(), e.getFatGrams(),
                e.getFiberGrams(), e.getProviderFoodId(), e.getFoodSource(), e.getMealType(), e.getConsumedAt());
    }
}
