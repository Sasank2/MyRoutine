package com.myroutine.water.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.myroutine.water.entity.WaterEntry;

public record WaterEntryResponse(Long id, BigDecimal amountMl, Instant consumedAt) {
    public static WaterEntryResponse from(WaterEntry e) {
        return new WaterEntryResponse(e.getId(), e.getAmountMl(), e.getConsumedAt());
    }
}
