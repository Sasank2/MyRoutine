package com.myroutine.dashboard.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.myroutine.common.security.CurrentUserService;
import com.myroutine.dashboard.dto.DashboardResponse;
import com.myroutine.dashboard.service.DashboardService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@SecurityRequirement(name = "basicAuth")
@RequestMapping("/api/v1/dashboard")
public class DashboardController {
    private final CurrentUserService currentUser;
    private final DashboardService dashboardService;

    public DashboardController(CurrentUserService currentUser, DashboardService dashboardService) {
        this.currentUser = currentUser;
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public DashboardResponse get(@RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @AuthenticationPrincipal UserDetails principal) {
        return dashboardService.get(currentUser.require(principal), date);
    }
}
