package com.myroutine.workout.controller;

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
import com.myroutine.workout.dto.WorkoutRequest;
import com.myroutine.workout.dto.WorkoutResponse;
import com.myroutine.workout.service.WorkoutService;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@SecurityRequirement(name = "basicAuth")
@RequestMapping("/api/v1/workouts")
public class WorkoutController {
    private final CurrentUserService currentUser;
    private final WorkoutService workoutService;

    public WorkoutController(CurrentUserService currentUser, WorkoutService workoutService) {
        this.currentUser = currentUser;
        this.workoutService = workoutService;
    }

    @PostMapping
    public ResponseEntity<WorkoutResponse> create(@Valid @RequestBody WorkoutRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.status(201).body(WorkoutResponse.from(
                workoutService.create(currentUser.require(principal), request)));
    }

    @PutMapping("/{id}")
    public WorkoutResponse update(@PathVariable Long id, @Valid @RequestBody WorkoutRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        return WorkoutResponse.from(workoutService.update(currentUser.require(principal).getId(), id, request));
    }

    @GetMapping
    public Page<WorkoutResponse> history(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @AuthenticationPrincipal UserDetails principal, Pageable pageable) {
        return workoutService.historyPage(currentUser.require(principal).getId(), startDate, endDate, pageable);
    }

    @GetMapping("/exercise-progress")
    public List<WorkoutService.ExerciseProgress> exerciseProgress(@RequestParam String exerciseName,
            @AuthenticationPrincipal UserDetails principal) {
        return workoutService.exerciseProgress(currentUser.require(principal).getId(), exerciseName);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        workoutService.delete(currentUser.require(principal).getId(), id);
        return ResponseEntity.noContent().build();
    }
}
