package com.althaf.solvit.auth.controller;

import com.althaf.solvit.auth.dto.UserAccountResponse;
import com.althaf.solvit.auth.entity.UserAccount;
import com.althaf.solvit.auth.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/auth") @RequiredArgsConstructor
public class AuthController {

    private final UserAccountRepository userAccountRepository;

    @GetMapping("/me")
    public ResponseEntity<UserAccountResponse> me(@AuthenticationPrincipal Jwt jwt) {
        UserAccount account = userAccountRepository.findByKeycloakId(jwt.getSubject())
            .orElseThrow(() -> new RuntimeException("Account not found"));
        return ResponseEntity.ok(toResponse(account));
    }

    @GetMapping("/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserAccountResponse>> allUsers() {
        return ResponseEntity.ok(userAccountRepository.findAll().stream().map(this::toResponse).toList());
    }

    @GetMapping("/public/health")
    public ResponseEntity<String> health() { return ResponseEntity.ok("Auth service running"); }

    private UserAccountResponse toResponse(UserAccount a) {
        return UserAccountResponse.builder().id(a.getId()).email(a.getEmail())
            .role(a.getRole()).active(a.isActive()).build();
    }
}
