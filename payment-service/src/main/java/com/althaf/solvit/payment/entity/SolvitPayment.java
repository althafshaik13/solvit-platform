package com.althaf.solvit.payment.entity;

import com.althaf.solvit.payment.enums.*;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "solvit_payments")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class SolvitPayment {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private String id;
    @Column(nullable = false) private String problemId;
    @Column(nullable = false) private String userId;
    @Column(nullable = false) private String solverId;
    @Column(nullable = false) private BigDecimal amount;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private PaymentStatus paymentStatus;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private EscrowStatus escrowStatus;
    private String razorpayOrderId;
    private String razorpayPaymentId;
    private String razorpaySignature;
    private String failureReason;
    @Column(nullable = false, updatable = false) private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @PrePersist protected void onCreate() {
        createdAt = LocalDateTime.now(); updatedAt = LocalDateTime.now();
        paymentStatus = PaymentStatus.PENDING; escrowStatus = EscrowStatus.HELD;
    }
    @PreUpdate protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
