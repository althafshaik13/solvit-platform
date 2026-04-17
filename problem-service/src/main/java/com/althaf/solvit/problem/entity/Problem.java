package com.althaf.solvit.problem.entity;

import com.althaf.solvit.problem.enums.*;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "problems")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Problem {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private String id;
    @Column(nullable = false) private String userId;
    @Column(nullable = false) private String title;
    @Column(columnDefinition = "TEXT") private String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private ProblemCategory category;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private UrgencyLevel urgency;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private ProblemStatus status;
    private String city;
    private String state;
    private String assignedSolverId;
    private BigDecimal quotedPrice;
    private String paymentOrderId;
    @Column(columnDefinition = "TEXT") private String aiActionableSteps; // AI-generated tips
    private LocalDateTime resolvedAt;
    @Column(nullable = false, updatable = false) private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @PrePersist protected void onCreate() {
        createdAt = LocalDateTime.now(); updatedAt = LocalDateTime.now(); status = ProblemStatus.POSTED;
    }
    @PreUpdate protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
