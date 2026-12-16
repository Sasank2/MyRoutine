package com.myroutine.nutrition.dto;
import java.math.BigDecimal;
import java.util.List;
public record FoodSearchResponse(List<Food> content,int page,int size,long totalElements,int totalPages){
 public record Food(String providerFoodId,String source,String name,String brand,String barcode,List<Serving> servings,Nutrients nutrientsPerServing){}
 public record Serving(String id,String label,BigDecimal amount,String unit,BigDecimal grams){}
 public record Nutrients(String servingId,BigDecimal calories,BigDecimal proteinGrams,BigDecimal carbohydratesGrams,BigDecimal fatGrams,BigDecimal fiberGrams){}
}
