package com.althaf.solvit.payment.service;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service @Slf4j
@ConditionalOnProperty(name = "razorpay.mode", havingValue = "live")
public class RazorpayGateway implements PaymentGateway {

    @Value("${razorpay.key.id}") private String keyId;
    @Value("${razorpay.key.secret}") private String keySecret;

    @Override
    public Map<String, Object> createOrder(BigDecimal amount, String currency, String receiptId) {
        try {
            long paise = amount.multiply(BigDecimal.valueOf(100)).longValue();
            String body = String.format("{\"amount\":%d,\"currency\":\"%s\",\"receipt\":\"%s\"}", paise, currency, receiptId);
            String creds = Base64.getEncoder().encodeToString((keyId + ":" + keySecret).getBytes(StandardCharsets.UTF_8));
            HttpRequest req = HttpRequest.newBuilder().uri(URI.create("https://api.razorpay.com/v1/orders"))
                .header("Authorization", "Basic " + creds).header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
            HttpResponse<String> resp = HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString());
            return new com.fasterxml.jackson.databind.ObjectMapper().readValue(resp.body(), Map.class);
        } catch (Exception e) { throw new RuntimeException("Razorpay error: " + e.getMessage()); }
    }

    @Override
    public boolean verifySignature(String orderId, String paymentId, String signature) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(keySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hash = mac.doFinal((orderId + "|" + paymentId).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash).equals(signature);
        } catch (Exception e) { return false; }
    }
}
