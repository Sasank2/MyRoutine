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
import org.springframework.web.bind.annotation.PatchMapping;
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
import com.myroutine.workout.dto.WorkoutStartRequest;
import com.myroutine.workout.dto.WorkoutProgressRequest;
import com.myroutine.workout.dto.WorkoutCompleteRequest;
import com.myroutine.workout.entity.WorkoutSession;
import com.myroutine.workout.enums.MuscleGroup;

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

    @PostMapping("/start") public ResponseEntity<WorkoutResponse> start(@Valid @RequestBody WorkoutStartRequest request,@AuthenticationPrincipal UserDetails p){return ResponseEntity.status(201).body(WorkoutResponse.from(workoutService.start(currentUser.require(p),request)));}
    @GetMapping("/active") public ResponseEntity<WorkoutResponse> active(@AuthenticationPrincipal UserDetails p){return workoutService.active(currentUser.require(p).getId()).map(w->ResponseEntity.ok(WorkoutResponse.from(w))).orElseGet(()->ResponseEntity.noContent().build());}
    @PatchMapping("/{id}/progress") public WorkoutResponse progress(@PathVariable Long id,@Valid @RequestBody WorkoutProgressRequest request,@AuthenticationPrincipal UserDetails p){return WorkoutResponse.from(workoutService.progress(currentUser.require(p).getId(),id,request));}
    @PostMapping("/{id}/complete") public WorkoutResponse complete(@PathVariable Long id,@Valid @RequestBody WorkoutCompleteRequest request,@AuthenticationPrincipal UserDetails p){return WorkoutResponse.from(workoutService.complete(currentUser.require(p).getId(),id,request));}
    @PostMapping("/{id}/cancel") public ResponseEntity<Void> cancel(@PathVariable Long id,@AuthenticationPrincipal UserDetails p){workoutService.cancel(currentUser.require(p).getId(),id);return ResponseEntity.noContent().build();}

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

    @GetMapping("/records") public List<WorkoutService.PersonalRecord> records(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate,@AuthenticationPrincipal UserDetails principal){LocalDate end=endDate==null?LocalDate.now():endDate;LocalDate start=startDate==null?end.minusDays(364):startDate;return workoutService.records(currentUser.require(principal).getId(),start,end);}
    @GetMapping("/volume") public WorkoutService.VolumeResponse volume(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate,@RequestParam(defaultValue="DAY") String bucket,@RequestParam(required=false) MuscleGroup muscleGroup,@AuthenticationPrincipal UserDetails principal){return workoutService.volume(currentUser.require(principal).getId(),startDate,endDate,bucket,muscleGroup);}
    @GetMapping("/{id}/previous-performance") public List<WorkoutService.PreviousPerformance> previous(@PathVariable Long id,@AuthenticationPrincipal UserDetails principal){return workoutService.previousPerformance(currentUser.require(principal).getId(),id);}

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        workoutService.delete(currentUser.require(principal).getId(), id);
        return ResponseEntity.noContent().build();
    }
}
