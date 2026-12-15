package com.myroutine.weight.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.myroutine.user.entity.User;
import com.myroutine.user.repository.FitnessProfileRepository;
import com.myroutine.user.enums.MeasurementUnit;
import com.myroutine.weight.dto.WeightEntryRequest;
import com.myroutine.weight.entity.WeightEntry;
import com.myroutine.weight.repository.WeightEntryRepository;

class WeightTrackingServiceTest {
    private WeightEntryRepository entries;
    private WeightTrackingService service;
    private User user;

    @BeforeEach
    void setUp() {
        entries = mock(WeightEntryRepository.class);
        service = new WeightTrackingService(entries, mock(FitnessProfileRepository.class));
        user = mock(User.class);
        when(user.getId()).thenReturn(10L);
    }

    @Test
    void storesPoundEntriesAsKilograms() {
        when(entries.existsByUserIdAndEntryDate(10L, java.time.LocalDate.of(2026, 1, 1))).thenReturn(false);
        when(entries.save(any(WeightEntry.class))).thenAnswer(call -> call.getArgument(0));

        WeightEntry saved = service.create(user, new WeightEntryRequest(java.time.LocalDate.of(2026, 1, 1),
                new BigDecimal("150"), MeasurementUnit.LB));

        assertEquals(new BigDecimal("68.039"), saved.getWeightKg());
    }
}
