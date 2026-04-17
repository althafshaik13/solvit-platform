package com.althaf.solvit.payment.service;
import java.math.BigDecimal;
import java.util.Map;
public interface PaymentGateway {
    Map<String, Object> createOrder(BigDecimal amount, String currency, String receiptId);
    boolean verifySignature(String orderId, String paymentId, String signature);
}
