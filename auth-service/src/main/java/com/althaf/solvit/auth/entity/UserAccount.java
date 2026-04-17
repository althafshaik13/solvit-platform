package com.althaf.solvit.auth.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name = "user_accounts")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class UserAccount {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private String id;
    @Column(nullable = false, unique = true) private String keycloakId;
    @Column(nullable = false, unique = true) private String email;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING) private UserRole role; // USER or SOLVER
    private boolean active = true;
    @Column(nullable = false, updatable = false) private LocalDateTime createdAt;
    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }
}
