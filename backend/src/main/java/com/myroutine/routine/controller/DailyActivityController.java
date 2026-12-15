package com.myroutine.routine.controller;

import java.time.LocalDate;
import java.util.List;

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
import com.myroutine.routine.dto.DailyActivityRequest;
import com.myroutine.routine.dto.DailyActivityResponse;
import com.myroutine.routine.dto.ProductivitySessionRequest;
import com.myroutine.routine.dto.ProductivitySessionResponse;
import com.myroutine.routine.service.DailyActivityService;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@SecurityRequirement(name = "basicAuth")
@RequestMapping("/api/v1/daily-activities")
public class DailyActivityController {
    private final CurrentUserService currentUser;
    private final DailyActivityService activityService;

    public DailyActivityController(CurrentUserService currentUser, DailyActivityService activityService) {
        this.currentUser = currentUser;
        this.activityService = activityService;
    }

    @PutMapping("/{date}")
    public DailyActivityResponse put(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @Valid @RequestBody DailyActivityRequest request, @AuthenticationPrincipal UserDetails principal) {
        return DailyActivityResponse.from(activityService.put(currentUser.require(principal), date, request));
    }

    @GetMapping("/{date}")
    public DailyActivityResponse get(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @AuthenticationPrincipal UserDetails principal) {
        return DailyActivityResponse.from(activityService.get(currentUser.require(principal).getId(), date));
    }

    @GetMapping
    public List<DailyActivityResponse> history(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @AuthenticationPrincipal UserDetails principal) {
        return activityService.history(currentUser.require(principal).getId(), startDate, endDate).stream()
                .map(DailyActivityResponse::from).toList();
    }

    @PostMapping("/{date}/productivity-sessions")
    public ResponseEntity<ProductivitySessionResponse> addSession(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @Valid @RequestBody ProductivitySessionRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.status(201).body(ProductivitySessionResponse.from(activityService
                .addProductivitySession(currentUser.require(principal).getId(), date, request)));
    }

    @PutMapping("/productivity-sessions/{id}")
    public ProductivitySessionResponse updateSession(@PathVariable Long id,
            @Valid @RequestBody ProductivitySessionRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        return ProductivitySessionResponse.from(activityService.updateProductivitySession(
                currentUser.require(principal).getId(), id, request));
    }

    @DeleteMapping("/productivity-sessions/{id}")
    public ResponseEntity<Void> deleteSession(@PathVariable Long id,
            @AuthenticationPrincipal UserDetails principal) {
        activityService.deleteProductivitySession(currentUser.require(principal).getId(), id);
        return ResponseEntity.noContent().build();
    }
}
