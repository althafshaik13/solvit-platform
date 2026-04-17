package com.althaf.solvit.payment.service;

import com.althaf.solvit.payment.dto.*;
import com.althaf.solvit.payment.entity.SolvitPayment;
import com.althaf.solvit.payment.enums.*;
import com.althaf.solvit.payment.repository.SolvitPaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Service @Slf4j @RequiredArgsConstructor
public class SolvitPaymentService {

    private final SolvitPaymentRepository paymentRepository;
    private final PaymentGateway paymentGateway;
    private final RestTemplate restTemplate;

    @Value("${notification.service.url}") private String notificationServiceUrl;
    @Value("${problem.service.url}") private String problemServiceUrl;

    @Transactional
    public PaymentResponse initiatePayment(InitiatePaymentRequest request) {
        Map<String, Object> gatewayOrder = paymentGateway.createOrder(request.getAmount(), "INR", request.getProblemId());

        SolvitPayment payment = SolvitPayment.builder()
            .problemId(request.getProblemId()).userId(request.getUserId())
            .solverId(request.getSolverId()).amount(request.getAmount())
            .razorpayOrderId((String) gatewayOrder.get("id"))
            .build();

        payment = paymentRepository.save(payment);
        log.info("Payment initiated for problem: {} | orderId: {}", request.getProblemId(), gatewayOrder.get("id"));
        return toResponse(payment);
    }

    @Transactional
    public PaymentResponse verifyAndHoldEscrow(VerifyPaymentRequest request) {
        SolvitPayment payment = paymentRepository.findByRazorpayOrderId(request.getRazorpayOrderId())
            .orElseThrow(() -> new RuntimeException("Payment not found"));

        boolean valid = paymentGateway.verifySignature(
            request.getRazorpayOrderId(), request.getRazorpayPaymentId(), request.getRazorpaySignature());

        payment.setRazorpayPaymentId(request.getRazorpayPaymentId());
        payment.setRazorpaySignature(request.getRazorpaySignature());
        payment.setPaymentStatus(valid ? PaymentStatus.CAPTURED : PaymentStatus.FAILED);
        // Funds held in escrow until problem is resolved
        payment.setEscrowStatus(valid ? EscrowStatus.HELD : null);
        paymentRepository.save(payment);

        if (valid) {
            notifyPaymentSuccess(payment);
            log.info("Payment captured and held in escrow for problem: {}", payment.getProblemId());
        }
        return toResponse(payment);
    }

    @Transactional
    public PaymentResponse releaseEscrow(String paymentId) {
        SolvitPayment payment = paymentRepository.findById(paymentId)
            .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (payment.getEscrowStatus() != EscrowStatus.HELD)
            throw new RuntimeException("Payment is not in escrow");

        // Release funds to solver (in real impl: call Razorpay transfer API)
        payment.setEscrowStatus(EscrowStatus.RELEASED_TO_SOLVER);
        paymentRepository.save(payment);

        // Mark problem resolved
        try {
            restTemplate.put(problemServiceUrl + "/api/problems/" + payment.getProblemId() +
                "/resolve?paymentOrderId=" + payment.getRazorpayOrderId(), null);
        } catch (Exception e) { log.error("Failed to mark problem resolved: {}", e.getMessage()); }

        notifyEscrowReleased(payment);
        log.info("Escrow released to solver: {} for problem: {}", payment.getSolverId(), payment.getProblemId());
        return toResponse(payment);
    }

    private void notifyPaymentSuccess(SolvitPayment p) {
        try {
            restTemplate.postForObject(notificationServiceUrl + "/api/notifications/send",
                Map.of("recipient", p.getUserId(), "channel", "SMS",
                    "subject", "SolvIt Payment Confirmed",
                    "body", "Your payment of Rs." + p.getAmount() + " is held securely. Solver will start shortly.",
                    "referenceId", p.getProblemId()), Map.class);
        } catch (Exception e) { log.error("Notification failed: {}", e.getMessage()); }
    }

    private void notifyEscrowReleased(SolvitPayment p) {
        try {
            restTemplate.postForObject(notificationServiceUrl + "/api/notifications/send",
                Map.of("recipient", p.getSolverId(), "channel", "SMS",
                    "subject", "SolvIt Payment Released",
                    "body", "Rs." + p.getAmount() + " has been released to your account. Great work!",
                    "referenceId", p.getProblemId()), Map.class);
        } catch (Exception e) { log.error("Notification failed: {}", e.getMessage()); }
    }

    private PaymentResponse toResponse(SolvitPayment p) {
        return PaymentResponse.builder().id(p.getId()).problemId(p.getProblemId())
            .userId(p.getUserId()).solverId(p.getSolverId())
            .razorpayOrderId(p.getRazorpayOrderId()).amount(p.getAmount())
            .paymentStatus(p.getPaymentStatus()).escrowStatus(p.getEscrowStatus())
            .createdAt(p.getCreatedAt()).build();
    }
}
