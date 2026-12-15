package com.myroutine.user.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import com.myroutine.user.entity.FitnessProfile;
import com.myroutine.user.enums.ActivityLevel;
import com.myroutine.user.enums.FitnessGoal;
import com.myroutine.user.enums.Gender;
import com.myroutine.user.enums.MeasurementUnit;

public record FitnessProfileResponse(Long id, LocalDate dateOfBirth, Gender gender,
        BigDecimal heightCm, BigDecimal startingWeightKg, BigDecimal targetWeightKg,
        ActivityLevel activityLevel, FitnessGoal fitnessGoal, Integer dailyCalorieTarget,
        BigDecimal dailyProteinTargetGrams, BigDecimal dailyWaterTargetMl,
        MeasurementUnit preferredWeightUnit, String timeZone, Instant createdAt, Instant updatedAt) {
    public static FitnessProfileResponse from(FitnessProfile profile) {
        return new FitnessProfileResponse(profile.getId(), profile.getDateOfBirth(), profile.getGender(),
                profile.getHeightCm(), profile.getStartingWeightKg(), profile.getTargetWeightKg(),
                profile.getActivityLevel(), profile.getFitnessGoal(), profile.getDailyCalorieTarget(),
                profile.getDailyProteinTargetGrams(), profile.getDailyWaterTargetMl(),
                profile.getPreferredWeightUnit(), profile.getTimeZone(), profile.getCreatedAt(), profile.getUpdatedAt());
    }
}
