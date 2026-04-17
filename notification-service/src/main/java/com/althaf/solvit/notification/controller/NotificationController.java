package com.althaf.solvit.notification.controller;
import com.althaf.solvit.notification.dto.SendRequest;
import com.althaf.solvit.notification.entity.Notification;
import com.althaf.solvit.notification.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/notifications") @RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;
    @PostMapping("/send")
    public ResponseEntity<Notification> send(@Valid @RequestBody SendRequest req) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(notificationService.queue(req));
    }
    @GetMapping("/reference/{id}")
    public ResponseEntity<List<Notification>> byRef(@PathVariable String id) {
        return ResponseEntity.ok(notificationService.getByReference(id));
    }
}
