package com.althaf.solvit.notification.entity;
import com.althaf.solvit.notification.enums.*;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name = "notifications") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private String id;
    @Column(nullable = false) private String recipient;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Channel channel;
    @Column(nullable = false) private String subject;
    @Column(columnDefinition = "TEXT", nullable = false) private String body;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private NotifStatus status;
    private String referenceId;
    private int attemptCount;
    private String lastError;
    @Column(nullable = false, updatable = false) private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); updatedAt = LocalDateTime.now(); status = NotifStatus.QUEUED; }
    @PreUpdate protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
