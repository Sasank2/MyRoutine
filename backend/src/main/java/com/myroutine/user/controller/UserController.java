package com.myroutine.user.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.myroutine.user.dto.ChangeEmailRequest;
import com.myroutine.user.dto.ChangePasswordRequest;
import com.myroutine.user.dto.RegisterUserRequest;
import com.myroutine.user.dto.UpdateUserRequest;
import com.myroutine.user.dto.UserResponse;
import com.myroutine.user.entity.User;
import com.myroutine.user.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterUserRequest request) {
        User user = userService.createUser(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(user.getId()).toUri();
        return ResponseEntity.created(location).body(UserResponse.from(user));
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "basicAuth")
    public UserResponse me(@AuthenticationPrincipal UserDetails principal) {
        return UserResponse.from(userService.getUserByEmail(principal.getUsername()));
    }

    @GetMapping("/{id}")
    @SecurityRequirement(name = "basicAuth")
    public UserResponse getById(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        User owner = userService.getUserByEmail(principal.getUsername());
        if (!owner.getId().equals(id)) {
            throw new org.springframework.security.access.AccessDeniedException("You cannot access this account");
        }
        return UserResponse.from(owner);
    }

    @PutMapping("/me")
    @SecurityRequirement(name = "basicAuth")
    public UserResponse update(@Valid @RequestBody UpdateUserRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        User owner = userService.getUserByEmail(principal.getUsername());
        return UserResponse.from(userService.updateUser(owner.getId(), request));
    }

    @PutMapping("/me/email")
    @SecurityRequirement(name = "basicAuth")
    public UserResponse changeEmail(@Valid @RequestBody ChangeEmailRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        User owner = userService.getUserByEmail(principal.getUsername());
        return UserResponse.from(userService.changeEmail(owner.getId(), request.email(), request.currentPassword()));
    }

    @PutMapping("/me/password")
    @SecurityRequirement(name = "basicAuth")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        User owner = userService.getUserByEmail(principal.getUsername());
        userService.changePassword(owner.getId(), request.currentPassword(), request.newPassword());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/me")
    @SecurityRequirement(name = "basicAuth")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal UserDetails principal) {
        User owner = userService.getUserByEmail(principal.getUsername());
        userService.deleteUser(owner.getId());
        return ResponseEntity.noContent().build();
    }
}
