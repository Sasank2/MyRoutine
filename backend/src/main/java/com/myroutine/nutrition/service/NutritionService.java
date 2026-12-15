package com.myroutine.nutrition.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.myroutine.common.exception.ResourceNotFoundException;
import com.myroutine.nutrition.dto.FoodEntryRequest;
import com.myroutine.nutrition.dto.NutritionDayResponse;
import com.myroutine.nutrition.entity.FoodEntry;
import com.myroutine.nutrition.repository.FoodEntryRepository;
import com.myroutine.user.entity.FitnessProfile;
import com.myroutine.user.entity.User;
import com.myroutine.user.repository.FitnessProfileRepository;

@Service
@Transactional
public class NutritionService {
    private final FoodEntryRepository entryRepository;
    private final FitnessProfileRepository profileRepository;

    public NutritionService(FoodEntryRepository entryRepository, FitnessProfileRepository profileRepository) {
        this.entryRepository = entryRepository;
        this.profileRepository = profileRepository;
    }

    public FoodEntry create(User user, FoodEntryRequest request) {
        FoodEntry entry = new FoodEntry(user);
        apply(entry, request);
        return entryRepository.save(entry);
    }

    public FoodEntry update(Long userId, Long id, FoodEntryRequest request) {
        FoodEntry entry = findOwned(userId, id);
        apply(entry, request);
        return entryRepository.save(entry);
    }

    @Transactional(readOnly = true)
    public NutritionDayResponse day(Long userId, LocalDate date) {
        FitnessProfile profile = profileRepository.findByUserId(userId).orElse(null);
        ZoneId zone = profile == null ? ZoneId.of("UTC") : ZoneId.of(profile.getTimeZone());
        var start = date.atStartOfDay(zone).toInstant();
        var end = date.plusDays(1).atStartOfDay(zone).toInstant();
        List<FoodEntry> entries = entryRepository
                .findByUserIdAndConsumedAtGreaterThanEqualAndConsumedAtLessThanOrderByConsumedAtAsc(userId, start, end);
        BigDecimal calories = sum(entries, FoodEntry::getCalories);
        BigDecimal protein = sum(entries, FoodEntry::getProteinGrams);
        BigDecimal carbs = sum(entries, FoodEntry::getCarbohydratesGrams);
        BigDecimal fat = sum(entries, FoodEntry::getFatGrams);
        Integer calorieTarget = profile == null ? null : profile.getDailyCalorieTarget();
        BigDecimal proteinTarget = profile == null ? null : profile.getDailyProteinTargetGrams();
        return new NutritionDayResponse(date, entries.stream().map(com.myroutine.nutrition.dto.FoodEntryResponse::from).toList(),
                calories, calorieTarget == null ? null : BigDecimal.valueOf(calorieTarget).subtract(calories),
                protein, proteinTarget == null ? null : proteinTarget.subtract(protein), carbs, fat);
    }

    public void delete(Long userId, Long id) { entryRepository.delete(findOwned(userId, id)); }

    private FoodEntry findOwned(Long userId, Long id) {
        return entryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Food entry not found"));
    }

    private void apply(FoodEntry e, FoodEntryRequest r) {
        e.setFoodName(r.foodName().trim());
        e.setQuantity(r.quantity());
        e.setQuantityUnit(r.quantityUnit().trim());
        e.setCalories(r.calories());
        e.setProteinGrams(r.proteinGrams());
        e.setCarbohydratesGrams(r.carbohydratesGrams());
        e.setFatGrams(r.fatGrams());
        e.setMealType(r.mealType());
        e.setConsumedAt(r.consumedAt().toInstant());
    }

    private BigDecimal sum(List<FoodEntry> entries,
            java.util.function.Function<FoodEntry, BigDecimal> value) {
        return entries.stream().map(value).filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
