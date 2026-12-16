package com.myroutine.nutrition.dto;import java.util.List;public record CopyFoodDayResponse(List<FoodEntryResponse> createdEntries,NutritionDayResponse targetSummary){}
