package com.example.LibraryAuthApplication.auth.DTO;

public record authResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresInSeconds
) {
}
