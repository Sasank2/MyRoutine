package com.myroutine.user.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.myroutine.common.security.CurrentUserService;
import com.myroutine.user.dto.FitnessProfileRequest;
import com.myroutine.user.dto.FitnessProfileResponse;
import com.myroutine.user.service.FitnessProfileService;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@SecurityRequirement(name = "basicAuth")
@RequestMapping("/api/v1/profile")
public class FitnessProfileController {
    private final CurrentUserService currentUserService;
    private final FitnessProfileService profileService;

    public FitnessProfileController(CurrentUserService currentUserService, FitnessProfileService profileService) {
        this.currentUserService = currentUserService;
        this.profileService = profileService;
    }

    @PostMapping
    public ResponseEntity<FitnessProfileResponse> create(@Valid @RequestBody FitnessProfileRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        var user = currentUserService.require(principal);
        return ResponseEntity.status(201).body(FitnessProfileResponse.from(
                profileService.create(user.getId(), user, request)));
    }

    @GetMapping
    public FitnessProfileResponse get(@AuthenticationPrincipal UserDetails principal) {
        var user = currentUserService.require(principal);
        return FitnessProfileResponse.from(profileService.get(user.getId()));
    }

    @PutMapping
    public FitnessProfileResponse update(@Valid @RequestBody FitnessProfileRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        var user = currentUserService.require(principal);
        return FitnessProfileResponse.from(profileService.update(user.getId(), request));
    }
}
