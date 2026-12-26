
package com.tomato.live.support;

import com.tomato.live.support.dto.SupportRequest;
import com.tomato.live.support.dto.SupportResponse;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class SupportService {

    private final OrderSupportTool orderSupportTool;
    private final GeminiSupportClient geminiClient;

    public SupportService(
            OrderSupportTool orderSupportTool,
            GeminiSupportClient geminiClient
    ) {
        this.orderSupportTool = orderSupportTool;
        this.geminiClient = geminiClient;
    }

    public SupportResponse ask(
            String email,
            SupportRequest request
    ) {

        Map<String, Object> order =
                orderSupportTool.getOrderDetails(
                        request.orderId(),
                        email
                );

        String status = String.valueOf(
                order.get("status")
        );

        String delayReason = classifyDelay(status);

        String answer = geminiClient.generateAnswer(
                request.question(),
                order
        );

        return new SupportResponse(
                request.orderId(),
                answer,
                delayReason
        );
    }

    private String classifyDelay(String status) {

        return switch (status) {

            case "CREATED", "PAYMENT_PENDING" ->
                    "AWAITING_PAYMENT";

            case "CONFIRMED" ->
                    "AWAITING_PREPARATION";

            case "PREPARING" ->
                    "FOOD_PREPARATION";

            case "READY" ->
                    "AWAITING_RIDER_ASSIGNMENT";

            case "ASSIGNED" ->
                    "AWAITING_PICKUP";

            case "PICKED_UP" ->
                    "OUT_FOR_DELIVERY";

            case "DELIVERED" ->
                    "DELIVERED";

            case "CANCELLED" ->
                    "CANCELLED";

            default -> "UNKNOWN";
        };
    }
}
