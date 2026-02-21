package com.example.LibraryAuthApplication.auth.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record signupRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(min = 10, max = 100) String password
) {
}
