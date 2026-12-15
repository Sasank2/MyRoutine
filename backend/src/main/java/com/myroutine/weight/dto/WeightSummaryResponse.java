package com.myroutine.weight.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record WeightSummaryResponse(BigDecimal currentWeightKg, BigDecimal changeKg,
        BigDecimal weeklyAverageKg, BigDecimal monthlyAverageKg,
        BigDecimal targetWeightKg, BigDecimal remainingToTargetKg) {
}
