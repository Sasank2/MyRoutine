package com.myroutine.weight.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
import com.myroutine.weight.dto.WeightEntryRequest;
import com.myroutine.weight.dto.WeightEntryResponse;
import com.myroutine.weight.dto.WeightSummaryResponse;
import com.myroutine.weight.service.WeightTrackingService;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@SecurityRequirement(name = "basicAuth")
@RequestMapping("/api/v1/weight-entries")
public class WeightTrackingController {
    private final CurrentUserService currentUserService;
    private final WeightTrackingService weightService;

    public WeightTrackingController(CurrentUserService currentUserService, WeightTrackingService weightService) {
        this.currentUserService = currentUserService;
        this.weightService = weightService;
    }

    @PostMapping
    public ResponseEntity<WeightEntryResponse> create(@Valid @RequestBody WeightEntryRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        var user = currentUserService.require(principal);
        return ResponseEntity.status(201).body(WeightEntryResponse.from(weightService.create(user, request)));
    }

    @GetMapping
    public Page<WeightEntryResponse> history(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @AuthenticationPrincipal UserDetails principal, Pageable pageable) {
        var user = currentUserService.require(principal);
        return weightService.historyPage(user.getId(), startDate, endDate, pageable)
                .map(WeightEntryResponse::from);
    }

    @GetMapping("/summary")
    public WeightSummaryResponse summary(
            @RequestParam(defaultValue = "") String asOf,
            @AuthenticationPrincipal UserDetails principal) {
        LocalDate date = asOf.isBlank() ? LocalDate.now() : LocalDate.parse(asOf);
        var user = currentUserService.require(principal);
        return weightService.summary(user.getId(), date);
    }

    @PutMapping("/{id}")
    public WeightEntryResponse update(@PathVariable Long id, @Valid @RequestBody WeightEntryRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        var user = currentUserService.require(principal);
        return WeightEntryResponse.from(weightService.update(user.getId(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        var user = currentUserService.require(principal);
        weightService.delete(user.getId(), id);
        return ResponseEntity.noContent().build();
    }
}
