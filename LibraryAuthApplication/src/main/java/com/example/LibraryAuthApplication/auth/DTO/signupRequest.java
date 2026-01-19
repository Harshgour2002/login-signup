package com.example.LibraryAuthApplication.auth.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public record signupRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Email should be valid")
        String email,
        
        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
        String password,
        
        @NotBlank(message = "Role is required")
        @Pattern(regexp = "^(GUEST|MEMBER|ADMIN)$", message = "Role must be GUEST, MEMBER, or ADMIN")
        String role
) {}
