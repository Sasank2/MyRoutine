package com.myroutine.user.dto;

import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public record UpdateUserRequest(
        @Size(max = 50) @Pattern(regexp = ".*\\S.*") String firstName,
        @Size(max = 50) @Pattern(regexp = ".*\\S.*") String lastName) {
}
