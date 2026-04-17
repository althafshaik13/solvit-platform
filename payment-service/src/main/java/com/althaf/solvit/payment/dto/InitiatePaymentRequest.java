package com.althaf.solvit.payment.dto;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
@Data
public class InitiatePaymentRequest {
    @NotBlank private String problemId;
    @NotBlank private String userId;
    @NotBlank private String solverId;
    @NotNull @DecimalMin("1.0") private BigDecimal amount;
}
