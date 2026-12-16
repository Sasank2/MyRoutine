package com.myroutine.nutrition.dto;import jakarta.validation.constraints.*;public record FoodFavoriteRequest(@NotBlank @Size(max=120) String foodName,@NotBlank @Size(max=24) String source){}
