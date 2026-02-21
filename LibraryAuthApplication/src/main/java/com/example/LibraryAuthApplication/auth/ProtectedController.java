package com.example.LibraryAuthApplication.auth;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ProtectedController {

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public Map<String, String> me() {
        return Map.of("status", "authenticated");
    }

    @GetMapping("/management/reports")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN') and hasAuthority('AUDIT_READ')")
    public Map<String, String> management() {
        return Map.of("area", "management");
    }

    @GetMapping("/admin/users")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('USER_DELETE')")
    public Map<String, String> admin() {
        return Map.of("area", "admin");
    }
}
