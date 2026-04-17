package com.althaf.solvit.payment.controller;

import com.althaf.solvit.payment.dto.*;
import com.althaf.solvit.payment.service.SolvitPaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/payments") @RequiredArgsConstructor
public class PaymentController {

    private final SolvitPaymentService paymentService;

    @PostMapping("/initiate")
    public ResponseEntity<PaymentResponse> initiate(@Valid @RequestBody InitiatePaymentRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.initiatePayment(req));
    }

    @PostMapping("/verify")
    public ResponseEntity<PaymentResponse> verify(@Valid @RequestBody VerifyPaymentRequest req) {
        return ResponseEntity.ok(paymentService.verifyAndHoldEscrow(req));
    }

    @PostMapping("/{id}/release-escrow")
    public ResponseEntity<PaymentResponse> release(@PathVariable String id) {
        return ResponseEntity.ok(paymentService.releaseEscrow(id));
    }
}
