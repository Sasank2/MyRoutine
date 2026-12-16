package com.myroutine.nutrition.dto;
import java.math.BigDecimal;import jakarta.validation.constraints.*;
public record UserFoodRequest(@NotBlank @Size(max=120) String name,@Size(max=120) String brand,@NotBlank @Size(max=80) String servingLabel,@Positive BigDecimal servingGrams,@NotNull @PositiveOrZero BigDecimal calories,@PositiveOrZero BigDecimal proteinGrams,@PositiveOrZero BigDecimal carbohydratesGrams,@PositiveOrZero BigDecimal fatGrams,@PositiveOrZero BigDecimal fiberGrams){}
