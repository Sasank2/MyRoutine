package com.myroutine.nutrition.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.myroutine.common.security.CurrentUserService;
import com.myroutine.nutrition.dto.FoodEntryRequest;
import com.myroutine.nutrition.dto.FoodEntryResponse;
import com.myroutine.nutrition.dto.NutritionDayResponse;
import com.myroutine.nutrition.service.NutritionService;
import com.myroutine.nutrition.dto.CopyFoodDayRequest;
import com.myroutine.nutrition.dto.CopyFoodDayResponse;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@SecurityRequirement(name = "basicAuth")
@RequestMapping("/api/v1/food-entries")
public class NutritionController {
    private final CurrentUserService currentUser;
    private final NutritionService nutritionService;

    public NutritionController(CurrentUserService currentUser, NutritionService nutritionService) {
        this.currentUser = currentUser;
        this.nutritionService = nutritionService;
    }

    @PostMapping
    public ResponseEntity<FoodEntryResponse> create(@Valid @RequestBody FoodEntryRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        var user = currentUser.require(principal);
        return ResponseEntity.status(201).body(FoodEntryResponse.from(nutritionService.create(user, request)));
    }

    @PostMapping("/copy-day") public ResponseEntity<CopyFoodDayResponse> copyDay(@Valid @RequestBody CopyFoodDayRequest request,@AuthenticationPrincipal UserDetails principal){var result=nutritionService.copyDay(currentUser.require(principal).getId(),request);return ResponseEntity.status(result.createdEntries().isEmpty()?200:201).body(result);}

    @PutMapping("/{id}")
    public FoodEntryResponse update(@PathVariable Long id, @Valid @RequestBody FoodEntryRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        var user = currentUser.require(principal);
        return FoodEntryResponse.from(nutritionService.update(user.getId(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        nutritionService.delete(currentUser.require(principal).getId(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/daily-summary")
    public NutritionDayResponse dailySummary(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @AuthenticationPrincipal UserDetails principal) {
        return nutritionService.day(currentUser.require(principal).getId(), date);
    }
}
