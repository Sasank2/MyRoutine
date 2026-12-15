package com.myroutine.habit.controller;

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
import com.myroutine.habit.dto.HabitHistoryResponse;
import com.myroutine.habit.dto.HabitRequest;
import com.myroutine.habit.dto.HabitResponse;
import com.myroutine.habit.service.HabitService;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@SecurityRequirement(name = "basicAuth")
@RequestMapping("/api/v1/habits")
public class HabitController {
    private final CurrentUserService currentUser;
    private final HabitService habitService;

    public HabitController(CurrentUserService currentUser, HabitService habitService) {
        this.currentUser = currentUser;
        this.habitService = habitService;
    }

    @PostMapping
    public ResponseEntity<HabitResponse> create(@Valid @RequestBody HabitRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.status(201).body(HabitResponse.from(
                habitService.create(currentUser.require(principal), request)));
    }

    @GetMapping
    public List<HabitResponse> list(@AuthenticationPrincipal UserDetails principal) {
        return habitService.list(currentUser.require(principal).getId()).stream().map(HabitResponse::from).toList();
    }

    @PutMapping("/{id}")
    public HabitResponse update(@PathVariable Long id, @Valid @RequestBody HabitRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        return HabitResponse.from(habitService.update(currentUser.require(principal).getId(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        habitService.delete(currentUser.require(principal).getId(), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/completions")
    public ResponseEntity<Void> complete(@PathVariable Long id, @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @AuthenticationPrincipal UserDetails principal) {
        habitService.complete(currentUser.require(principal).getId(), id, date);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/completions")
    public ResponseEntity<Void> uncomplete(@PathVariable Long id, @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @AuthenticationPrincipal UserDetails principal) {
        habitService.uncomplete(currentUser.require(principal).getId(), id, date);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/history")
    public HabitHistoryResponse history(@PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @AuthenticationPrincipal UserDetails principal) {
        return habitService.history(currentUser.require(principal).getId(), id, startDate, endDate);
    }
}
