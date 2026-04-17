package com.althaf.solvit.problem.dto;
import com.althaf.solvit.problem.enums.*;
import lombok.Builder; import lombok.Data;
import java.math.BigDecimal; import java.time.LocalDateTime;
@Data @Builder
public class ProblemResponse {
    private String id, userId, title, description, city;
    private ProblemCategory category;
    private UrgencyLevel urgency;
    private ProblemStatus status;
    private String assignedSolverId;
    private BigDecimal quotedPrice;
    private String aiActionableSteps;
    private LocalDateTime createdAt;
}
