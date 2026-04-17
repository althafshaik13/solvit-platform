package com.althaf.solvit.payment.dto;
import com.althaf.solvit.payment.enums.*;
import lombok.Builder; import lombok.Data;
import java.math.BigDecimal; import java.time.LocalDateTime;
@Data @Builder
public class PaymentResponse {
    private String id, problemId, userId, solverId, razorpayOrderId;
    private BigDecimal amount;
    private PaymentStatus paymentStatus;
    private EscrowStatus escrowStatus;
    private LocalDateTime createdAt;
}
