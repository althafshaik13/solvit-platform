package com.althaf.solvit.problem.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "problem_bids")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ProblemBid {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private String id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "problem_id") private Problem problem;
    @Column(nullable = false) private String solverId;
    @Column(nullable = false) private String solverName;
    @Column(nullable = false) private BigDecimal quotedPrice;
    private String message;
    private Integer estimatedMinutes;
    @Enumerated(EnumType.STRING) private BidStatus status;
    @Column(nullable = false, updatable = false) private LocalDateTime createdAt;
    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); status = BidStatus.PENDING; }
}
