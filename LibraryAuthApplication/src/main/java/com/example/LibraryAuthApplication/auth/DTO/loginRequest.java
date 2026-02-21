package com.example.LibraryAuthApplication.auth.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record loginRequest(
        @NotBlank @Email String email,
        @NotBlank String password
) {
}
