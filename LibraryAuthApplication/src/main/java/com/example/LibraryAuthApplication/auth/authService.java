package com.example.LibraryAuthApplication.auth;

import com.example.LibraryAuthApplication.auth.DTO.*;
import com.example.LibraryAuthApplication.security.JwtUtil;
import com.example.LibraryAuthApplication.security.TokenHashUtil;
import com.example.LibraryAuthApplication.user.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
public class authService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final long refreshExpirationMs;

    public authService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtUtil jwtUtil,
                       @Value("${security.jwt.refresh-expiration-ms}") long refreshExpirationMs) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    @Transactional
    public void signup(signupRequest request) {
        String normalizedEmail = request.email().toLowerCase(Locale.ROOT);
        if (userRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }

        Role role = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseThrow(() -> new IllegalStateException("Default role not configured: ROLE_USER"));

        User user = User.builder()
                .email(normalizedEmail)
                .password(passwordEncoder.encode(request.password()))
                .roles(Set.of(role))
                .enabled(true)
                .build();

        userRepository.save(user);
    }

    @Transactional
    public authResponse login(loginRequest request) {
        String normalizedEmail = request.email().toLowerCase(Locale.ROOT);
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
        );

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return issueTokens(user);
    }

    @Transactional
    public authResponse refresh(refreshTokenRequest request) {
        String refreshTokenHash = TokenHashUtil.sha256(request.refreshToken());
        RefreshToken refreshToken = refreshTokenRepository.findByTokenHashAndRevokedFalse(refreshTokenHash)
                .orElseThrow(() -> new IllegalArgumentException("Refresh token is invalid"));

        if (refreshToken.getExpiresAt().isBefore(Instant.now())) {
            refreshToken.setRevoked(true);
            throw new IllegalArgumentException("Refresh token expired");
        }

        refreshToken.setRevoked(true);
        return issueTokens(refreshToken.getUser());
    }

    @Transactional
    public void logout(refreshTokenRequest request) {
        String refreshTokenHash = TokenHashUtil.sha256(request.refreshToken());
        refreshTokenRepository.findByTokenHashAndRevokedFalse(refreshTokenHash)
                .ifPresent(token -> token.setRevoked(true));
    }

    private authResponse issueTokens(User user) {
        List<String> roles = user.getRoles().stream().map(role -> role.getName().name()).toList();
        List<String> permissions = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(permission -> permission.getName().name())
                .distinct()
                .toList();

        String accessToken = jwtUtil.generateAccessToken(user.getEmail(),
                Map.of("roles", roles, "permissions", permissions));

        String refreshTokenRaw = UUID.randomUUID() + "." + UUID.randomUUID();
        String refreshTokenHash = TokenHashUtil.sha256(refreshTokenRaw);
        refreshTokenRepository.save(RefreshToken.builder()
                .tokenHash(refreshTokenHash)
                .expiresAt(Instant.now().plusMillis(refreshExpirationMs))
                .user(user)
                .build());

        return new authResponse(accessToken, refreshTokenRaw, "Bearer", jwtUtil.getAccessExpirationMs() / 1000);
    }
}
