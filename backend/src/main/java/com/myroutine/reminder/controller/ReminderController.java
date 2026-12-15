package com.myroutine.reminder.controller;

import java.util.List;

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
import org.springframework.web.bind.annotation.RestController;

import com.myroutine.common.security.CurrentUserService;
import com.myroutine.reminder.dto.ReminderRequest;
import com.myroutine.reminder.dto.ReminderResponse;
import com.myroutine.reminder.service.ReminderService;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@SecurityRequirement(name = "basicAuth")
@RequestMapping("/api/v1/reminders")
public class ReminderController {
    private final CurrentUserService currentUser;
    private final ReminderService reminderService;

    public ReminderController(CurrentUserService currentUser, ReminderService reminderService) {
        this.currentUser = currentUser;
        this.reminderService = reminderService;
    }

    @PostMapping
    public ResponseEntity<ReminderResponse> create(@Valid @RequestBody ReminderRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.status(201).body(ReminderResponse.from(
                reminderService.create(currentUser.require(principal), request)));
    }

    @GetMapping
    public List<ReminderResponse> list(@AuthenticationPrincipal UserDetails principal) {
        return reminderService.list(currentUser.require(principal).getId()).stream()
                .map(ReminderResponse::from).toList();
    }

    @PutMapping("/{id}")
    public ReminderResponse update(@PathVariable Long id, @Valid @RequestBody ReminderRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        return ReminderResponse.from(reminderService.update(currentUser.require(principal).getId(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        reminderService.delete(currentUser.require(principal).getId(), id);
        return ResponseEntity.noContent().build();
    }
}
