
package com.tomato.live.payment;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/webhook")
    public ResponseEntity<Map<String, String>> webhook(
            @RequestBody String rawBody,
            @RequestHeader(
                    value = "X-Signature",
                    required = false
            ) String signature
    ) {

        String result = paymentService.processWebhook(
                rawBody,
                signature
        );

        return ResponseEntity.ok(
                Map.of("message", result)
        );
    }
}
