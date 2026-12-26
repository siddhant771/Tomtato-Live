
package com.tomato.live.payment;


import com.tomato.live.order.Order;
import com.tomato.live.order.OrderRepository;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;

@Service
public class PaymentService {

    private final PaymentEventRepository paymentEventRepository;
    private final OrderRepository orderRepository;
    private final ObjectMapper objectMapper;

    @Value("${app.payment.webhook-secret}")
    private String webhookSecret;

    public PaymentService(
            PaymentEventRepository paymentEventRepository,
            OrderRepository orderRepository,
            ObjectMapper objectMapper
    ) {
        this.paymentEventRepository = paymentEventRepository;
        this.orderRepository = orderRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public String processWebhook(
            String rawBody,
            String signatureHeader
    ) {

        verifySignature(rawBody, signatureHeader);

        try {
            JsonNode root = objectMapper.readTree(rawBody);

            String eventId = root.path("id").asText();
            String eventType = root.path("type").asText();

            JsonNode data = root.path("data");

            Long orderId = data.path("order_id").asLong();
            BigDecimal amount = new BigDecimal(
                    data.path("amount").asText()
            );

            if (eventId.isBlank() || orderId <= 0) {
                throw new IllegalArgumentException(
                        "Invalid payment event"
                );
            }

            if (!"payment.succeeded".equals(eventType)) {
                throw new IllegalArgumentException(
                        "Unsupported payment event type"
                );
            }

            if (amount.signum() <= 0) {
                throw new IllegalArgumentException(
                        "Invalid payment amount"
                );
            }

            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Order not found"));

            if (order.getTotal().compareTo(amount) != 0) {
                throw new IllegalArgumentException(
                        "Payment amount does not match order total"
                );
            }

            // Insert the event once. Duplicate deliveries are harmless.
            int inserted = paymentEventRepository.insertIfNotExists(
                    eventId,
                    orderId,
                    eventType,
                    amount
            );

            if (inserted == 0) {
                return "Webhook already processed";
            }

            // Confirm only an eligible order.
            if (order.getStatus().name().equals("CONFIRMED")) {
                return "Payment already confirmed";
            }

            int updated = orderRepository.confirmPayment(orderId);

            if (updated != 1) {
                throw new IllegalStateException(
                        "Order cannot be confirmed from its current status"
                );
            }

            return "Payment confirmed";

        } catch (IllegalArgumentException |
                 IllegalStateException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new IllegalArgumentException(
                    "Invalid webhook payload"
            );
        }
    }

    private void verifySignature(
            String rawBody,
            String signatureHeader
    ) {

        if (signatureHeader == null || signatureHeader.isBlank()) {
            throw new IllegalArgumentException(
                    "Missing payment signature"
            );
        }

        String timestamp = null;
        String receivedSignature = null;

        for (String part : signatureHeader.split(",")) {
            String[] values = part.trim().split("=", 2);

            if (values.length != 2) {
                continue;
            }

            if ("t".equals(values[0])) {
                timestamp = values[1];
            } else if ("v1".equals(values[0])) {
                receivedSignature = values[1];
            }
        }

        if (timestamp == null || receivedSignature == null) {
            throw new IllegalArgumentException(
                    "Invalid signature format"
            );
        }

        long timestampSeconds;

        try {
            timestampSeconds = Long.parseLong(timestamp);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Invalid signature timestamp"
            );
        }

        long currentSeconds = Instant.now().getEpochSecond();

        if (Math.abs(currentSeconds - timestampSeconds) > 300) {
            throw new IllegalArgumentException(
                    "Webhook timestamp expired"
            );
        }

        try {
            String signedPayload = timestamp + "." + rawBody;
            System.out.println("JAVA PAYLOAD: [" + signedPayload + "]");
            System.out.println("JAVA SECRET: [" + webhookSecret + "]");
            System.out.println("JAVA RECEIVED SIGNATURE: [" + receivedSignature + "]");

            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec key = new SecretKeySpec(
                    webhookSecret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );

            mac.init(key);

            byte[] expectedBytes = mac.doFinal(
                    signedPayload.getBytes(StandardCharsets.UTF_8)
            );

            StringBuilder expected = new StringBuilder();

            for (byte value : expectedBytes) {
                expected.append(
                        String.format("%02x", value & 0xff)
                );
            }

            boolean valid = MessageDigest.isEqual(
                    expected.toString().getBytes(StandardCharsets.UTF_8),
                    receivedSignature.getBytes(StandardCharsets.UTF_8)
            );

            if (!valid) {
                throw new IllegalArgumentException(
                        "Invalid payment signature"
                );
            }

        } catch (IllegalArgumentException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Signature verification failed"
            );
        }
    }
}
