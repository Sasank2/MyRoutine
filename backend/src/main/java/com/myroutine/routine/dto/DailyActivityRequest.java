package com.myroutine.routine.dto;

import java.time.LocalTime;

import jakarta.validation.constraints.Size;

public record DailyActivityRequest(LocalTime wakeUpTime, LocalTime bedtime, @Size(max = 4000) String notes) {
}
