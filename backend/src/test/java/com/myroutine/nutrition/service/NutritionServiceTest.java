package com.myroutine.nutrition.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.myroutine.nutrition.entity.FoodEntry;
import com.myroutine.nutrition.repository.FoodEntryRepository;
import com.myroutine.user.entity.FitnessProfile;
import com.myroutine.user.entity.User;
import com.myroutine.user.repository.FitnessProfileRepository;

class NutritionServiceTest {
    @Test
    void dailySummaryCalculatesConsumedAndRemainingTargets() {
        FoodEntryRepository entries = mock(FoodEntryRepository.class);
        FitnessProfileRepository profiles = mock(FitnessProfileRepository.class);
        User user = mock(User.class);
        when(user.getId()).thenReturn(9L);
        FitnessProfile profile = new FitnessProfile(user);
        profile.setDailyCalorieTarget(2000);
        profile.setDailyProteinTargetGrams(new BigDecimal("120"));
        when(profiles.findByUserId(9L)).thenReturn(Optional.of(profile));
        FoodEntry entry = new FoodEntry(user);
        entry.setCalories(new BigDecimal("450"));
        entry.setProteinGrams(new BigDecimal("35"));
        entry.setCarbohydratesGrams(new BigDecimal("50"));
        entry.setFatGrams(new BigDecimal("12"));
        when(entries.findByUserIdAndConsumedAtGreaterThanEqualAndConsumedAtLessThanOrderByConsumedAtAsc(
                eq(9L), any(Instant.class), any(Instant.class))).thenReturn(List.of(entry));

        var summary = new NutritionService(entries, profiles).day(9L, LocalDate.of(2026, 1, 5));

        assertEquals(new BigDecimal("450"), summary.caloriesConsumed());
        assertEquals(new BigDecimal("1550"), summary.caloriesRemaining());
        assertEquals(new BigDecimal("35"), summary.proteinConsumedGrams());
        assertEquals(new BigDecimal("85"), summary.proteinRemainingGrams());
    }
}
