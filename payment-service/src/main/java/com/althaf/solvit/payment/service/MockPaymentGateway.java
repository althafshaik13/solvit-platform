package com.althaf.solvit.payment.service;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.*;
@Service
@ConditionalOnProperty(name = "razorpay.mode", havingValue = "mock", matchIfMissing = true)
public class MockPaymentGateway implements PaymentGateway {
    @Override
    public Map<String, Object> createOrder(BigDecimal amount, String currency, String receiptId) {
        return Map.of("id", "mock_order_" + UUID.randomUUID().toString().substring(0, 8),
            "amount", amount.multiply(BigDecimal.valueOf(100)).longValue(), "currency", currency, "status", "created");
    }
    @Override
    public boolean verifySignature(String orderId, String paymentId, String signature) {
        return signature != null && !signature.isEmpty();
    }
}
