package com.althaf.solvit.problem.dto;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
@Data
public class PlaceBidRequest {
    @NotBlank private String solverId;
    @NotBlank private String solverName;
    @NotNull @DecimalMin("1.0") private BigDecimal quotedPrice;
    private String message;
    private Integer estimatedMinutes;
}
