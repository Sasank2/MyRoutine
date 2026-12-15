package com.myroutine.water.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record WaterDayResponse(LocalDate date, List<WaterEntryResponse> entries,
        BigDecimal consumedMl, BigDecimal targetMl, BigDecimal remainingMl) {
}
