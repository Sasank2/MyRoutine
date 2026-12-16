package com.myroutine.nutrition.dto;
import java.math.BigDecimal;import com.myroutine.nutrition.entity.UserFood;
public record UserFoodResponse(Long id,String name,String brand,String servingLabel,BigDecimal servingGrams,BigDecimal calories,BigDecimal proteinGrams,BigDecimal carbohydratesGrams,BigDecimal fatGrams,BigDecimal fiberGrams){public static UserFoodResponse from(UserFood f){return new UserFoodResponse(f.getId(),f.getName(),f.getBrand(),f.getServingLabel(),f.getServingGrams(),f.getCalories(),f.getProteinGrams(),f.getCarbohydratesGrams(),f.getFatGrams(),f.getFiberGrams());}}
