package com.example.LibraryAuthApplication.auth.DTO;

import jakarta.validation.constraints.NotBlank;

public record refreshTokenRequest(@NotBlank String refreshToken) {
}
