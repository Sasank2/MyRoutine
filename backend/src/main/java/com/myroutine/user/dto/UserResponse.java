package com.myroutine.user.dto;

import java.time.Instant;

import com.myroutine.user.entity.User;

public record UserResponse(Long id, String firstName, String lastName, String email,
        Instant createdAt, Instant updatedAt) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(),
                user.getCreatedAt(), user.getUpdatedAt());
    }
}
