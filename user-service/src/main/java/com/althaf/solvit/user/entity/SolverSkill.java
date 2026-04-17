package com.althaf.solvit.user.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "solver_skills")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class SolverSkill {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private String id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "solver_id", nullable = false)
    private UserProfile solver;
    @Column(nullable = false) private String category; // PLUMBING, ELECTRICAL, LEGAL, MEDICAL_ADVICE, etc.
    private String description;
    private Integer yearsOfExperience;
    private boolean verified = false;
}
