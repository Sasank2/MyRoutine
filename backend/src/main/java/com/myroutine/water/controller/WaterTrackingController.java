package com.myroutine.water.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.myroutine.common.security.CurrentUserService;
import com.myroutine.water.dto.WaterDayResponse;
import com.myroutine.water.dto.WaterEntryRequest;
import com.myroutine.water.dto.WaterEntryResponse;
import com.myroutine.water.service.WaterTrackingService;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@SecurityRequirement(name = "basicAuth")
@RequestMapping("/api/v1/water-entries")
public class WaterTrackingController {
    private final CurrentUserService currentUser;
    private final WaterTrackingService waterService;

    public WaterTrackingController(CurrentUserService currentUser, WaterTrackingService waterService) {
        this.currentUser = currentUser;
        this.waterService = waterService;
    }

    @PostMapping
    public ResponseEntity<WaterEntryResponse> create(@Valid @RequestBody WaterEntryRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.status(201).body(WaterEntryResponse.from(
                waterService.create(currentUser.require(principal), request)));
    }

    @PutMapping("/{id}")
    public WaterEntryResponse update(@PathVariable Long id, @Valid @RequestBody WaterEntryRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        return WaterEntryResponse.from(waterService.update(currentUser.require(principal).getId(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        waterService.delete(currentUser.require(principal).getId(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/daily-summary")
    public WaterDayResponse dailySummary(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @AuthenticationPrincipal UserDetails principal) {
        return waterService.day(currentUser.require(principal).getId(), date);
    }
}
