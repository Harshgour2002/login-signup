package com.example.LibraryAuthApplication.auth;


import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.LibraryAuthApplication.user.UserRepository;
import com.example.LibraryAuthApplication.user.Role;
import com.example.LibraryAuthApplication.user.RoleName;
import com.example.LibraryAuthApplication.user.User;
import com.example.LibraryAuthApplication.auth.DTO.authResponse;
import com.example.LibraryAuthApplication.auth.DTO.loginRequest;
import com.example.LibraryAuthApplication.auth.DTO.signupRequest;
import com.example.LibraryAuthApplication.security.JwtUtil;
import java.util.Set;

@Service
public class authService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public authService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    // ===================== SIGN UP =====================
    public void signup(signupRequest request) {

        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new RuntimeException("Email already registered");
        }

        Role role = Role.builder()
                .name(RoleName.valueOf("ROLE_" + request.role()))
                .build();

        User user = User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .roles(Set.of(role))
                .build();

        userRepository.save(user);
    }

    // ===================== LOGIN =====================
    public authResponse login(loginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = jwtUtil.generateToken(
                user.getEmail(),
                user.getRoles().stream()
                        .map(r -> r.getName().name())
                        .toList()
        );

        return new authResponse(token);
    }
}