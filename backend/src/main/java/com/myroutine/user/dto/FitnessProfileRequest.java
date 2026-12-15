package com.myroutine.user.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.myroutine.user.enums.ActivityLevel;
import com.myroutine.user.enums.FitnessGoal;
import com.myroutine.user.enums.Gender;
import com.myroutine.user.enums.MeasurementUnit;

import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record FitnessProfileRequest(
        @Past LocalDate dateOfBirth,
        Gender gender,
        @Positive BigDecimal heightCm,
        @Positive BigDecimal startingWeightKg,
        @Positive BigDecimal targetWeightKg,
        ActivityLevel activityLevel,
        FitnessGoal fitnessGoal,
        @Positive Integer dailyCalorieTarget,
        @Positive BigDecimal dailyProteinTargetGrams,
        @Positive BigDecimal dailyWaterTargetMl,
        MeasurementUnit preferredWeightUnit,
        @Size(max = 64) String timeZone) {
}
