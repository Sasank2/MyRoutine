package com.myroutine.nutrition.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record NutritionDayResponse(LocalDate date, List<FoodEntryResponse> entries,
        BigDecimal caloriesConsumed, BigDecimal caloriesRemaining,
        BigDecimal proteinConsumedGrams, BigDecimal proteinRemainingGrams,
        BigDecimal carbohydratesGrams, BigDecimal fatGrams, BigDecimal fiberConsumedGrams) {
}
