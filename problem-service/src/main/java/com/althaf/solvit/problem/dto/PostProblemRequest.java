package com.althaf.solvit.problem.dto;
import com.althaf.solvit.problem.enums.*;
import jakarta.validation.constraints.*;
import lombok.Data;
@Data
public class PostProblemRequest {
    @NotBlank private String userId;
    @NotBlank private String title;
    private String description;
    @NotNull private ProblemCategory category;
    @NotNull private UrgencyLevel urgency;
    @NotBlank private String city;
    private String state;
}
