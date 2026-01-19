package com.example.LibraryAuthApplication.auth;

import com.example.LibraryAuthApplication.auth.DTO.authResponse;
import com.example.LibraryAuthApplication.auth.DTO.loginRequest;
import com.example.LibraryAuthApplication.auth.DTO.signupRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class authController {

    private final authService authService;

    public authController(authService authService) {
        this.authService = authService;
    }

    // ===================== SIGN UP =====================
    @PostMapping("/signup")
    public ResponseEntity<String> signup(@Valid @RequestBody signupRequest request) {
        authService.signup(request);
        return ResponseEntity.ok("User registered successfully");
    }

    // ===================== LOGIN =====================
    @PostMapping("/login")
    public ResponseEntity<authResponse> login(@Valid @RequestBody loginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}