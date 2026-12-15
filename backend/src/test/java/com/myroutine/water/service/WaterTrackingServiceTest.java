package com.myroutine.water.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.myroutine.user.entity.User;
import com.myroutine.user.repository.FitnessProfileRepository;
import com.myroutine.water.dto.WaterEntryRequest;
import com.myroutine.water.entity.WaterEntry;
import com.myroutine.water.enums.WaterUnit;
import com.myroutine.water.repository.WaterEntryRepository;

class WaterTrackingServiceTest {
    private WaterEntryRepository entries;
    private WaterTrackingService service;

    @BeforeEach
    void setUp() {
        entries = mock(WaterEntryRepository.class);
        service = new WaterTrackingService(entries, mock(FitnessProfileRepository.class));
    }

    @Test
    void convertsFluidOuncesToMilliliters() {
        when(entries.save(any(WaterEntry.class))).thenAnswer(call -> call.getArgument(0));
        User user = mock(User.class);
        WaterEntry saved = service.create(user, new WaterEntryRequest(new BigDecimal("8"), WaterUnit.FL_OZ,
                OffsetDateTime.parse("2026-01-01T08:00:00-08:00")));
        assertEquals(new BigDecimal("236.59"), saved.getAmountMl());
    }
}
