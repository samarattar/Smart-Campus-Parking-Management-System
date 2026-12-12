package com.smartcampus.parking.dto;

import com.smartcampus.parking.entity.Role;
import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank(message = "Full name is required") String fullName,
        @NotBlank(message = "University ID is required") String universityId,
        @NotBlank(message = "Email is required") @Email(message = "Email format is invalid") String email,
        @NotBlank(message = "Password is required") @Size(min = 8, message = "Password must be at least 8 characters") String password,
        @NotNull(message = "Role is required (Student or Faculty)") Role role) {
}
