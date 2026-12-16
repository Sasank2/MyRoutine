package com.myroutine.user.dto;import java.time.Instant;public record OnboardingResponse(boolean completed,Instant completedAt,boolean profileExists,String timeZone){}
