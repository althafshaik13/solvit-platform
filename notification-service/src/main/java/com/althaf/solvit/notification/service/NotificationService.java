package com.althaf.solvit.notification.service;

import com.althaf.solvit.notification.dto.SendRequest;
import com.althaf.solvit.notification.entity.Notification;
import com.althaf.solvit.notification.enums.*;
import com.althaf.solvit.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service @Slf4j @RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final JavaMailSender mailSender;

    @Value("${msg91.auth.key}") private String msg91Key;
    @Value("${msg91.template.id}") private String msg91Template;
    @Value("${fcm.server.key}") private String fcmKey;

    @Transactional
    public Notification queue(SendRequest req) {
        Notification n = Notification.builder()
            .recipient(req.getRecipient()).channel(req.getChannel())
            .subject(req.getSubject()).body(req.getBody())
            .referenceId(req.getReferenceId()).build();
        n = notificationRepository.save(n);
        dispatchAsync(n.getId());
        return n;
    }

    @Async
    public void dispatchAsync(String id) {
        Notification n = notificationRepository.findById(id).orElseThrow();
        dispatch(n);
    }

    @Transactional
    public void dispatch(Notification n) {
        n.setAttemptCount(n.getAttemptCount() + 1);
        try {
            switch (n.getChannel()) {
                case SMS -> sendSms(n.getRecipient(), n.getBody());
                case EMAIL -> sendEmail(n.getRecipient(), n.getSubject(), n.getBody());
                case PUSH -> sendPush(n.getRecipient(), n.getSubject(), n.getBody());
                default -> log.warn("Unsupported channel: {}", n.getChannel());
            }
            n.setStatus(NotifStatus.SENT);
            log.info("Notification sent [{}] to {}", n.getChannel(), n.getRecipient());
        } catch (Exception e) {
            log.error("Dispatch failed [{}]: {}", n.getChannel(), e.getMessage());
            n.setLastError(e.getMessage());
            n.setStatus(n.getAttemptCount() >= 3 ? NotifStatus.DEAD_LETTER : NotifStatus.FAILED);
        }
        notificationRepository.save(n);
    }

    @Retryable(retryFor = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 2000))
    public void sendSms(String phone, String body) throws Exception {
        String p = phone.startsWith("+") ? phone.substring(1) : phone;
        String json = String.format("{\"template_id\":\"%s\",\"recipients\":[{\"mobiles\":\"%s\",\"var1\":\"%s\"}]}", msg91Template, p, body.replace("\"","'"));
        HttpRequest req = HttpRequest.newBuilder().uri(URI.create("https://api.msg91.com/api/v5/flow/"))
            .header("authkey", msg91Key).header("Content-Type", "application/JSON")
            .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8)).build();
        HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString());
    }

    @Retryable(retryFor = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 2000))
    public void sendEmail(String to, String subject, String body) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(to); msg.setSubject(subject); msg.setText(body);
        mailSender.send(msg);
    }

    @Retryable(retryFor = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 2000))
    public void sendPush(String token, String title, String body) throws Exception {
        String json = String.format("{\"to\":\"%s\",\"notification\":{\"title\":\"%s\",\"body\":\"%s\"},\"priority\":\"high\"}", token, title, body);
        HttpRequest req = HttpRequest.newBuilder().uri(URI.create("https://fcm.googleapis.com/fcm/send"))
            .header("Authorization", "key=" + fcmKey).header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8)).build();
        HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString());
    }

    @Scheduled(fixedDelay = 300000)
    public void retryFailed() {
        List<Notification> failed = notificationRepository.findByStatusAndAttemptCountLessThan(NotifStatus.FAILED, 3);
        log.info("Retrying {} failed notifications", failed.size());
        failed.forEach(this::dispatch);
    }

    public List<Notification> getByReference(String referenceId) {
        return notificationRepository.findByReferenceId(referenceId);
    }
}
