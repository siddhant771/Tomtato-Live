
package com.tomato.live.support;

import com.tomato.live.support.dto.SupportRequest;
import com.tomato.live.support.dto.SupportResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SupportServiceTest {

    @Mock
    private OrderSupportTool orderSupportTool;

    @Mock
    private GeminiSupportClient geminiClient;

    @InjectMocks
    private SupportService supportService;

    private final String customerEmail = "customer@test.com";

    @ParameterizedTest
    @CsvSource({
            "Where is my order?,ASSIGNED",
            "Has the rider been assigned?,ASSIGNED",
            "Why is my order taking time?,PREPARING",
            "Has my order been delivered?,DELIVERED"
    })
    void shouldAnswerQuestionsUsingActualOrderData(
            String question,
            String status
    ) {

        // Actual order information returned by the database tool.
        Map<String, Object> order = new java.util.HashMap<>();

        order.put("id", 1L);
        order.put("status", status);
        order.put("total", 499.00);

        order.put(
                "rider_id",
                status.equals("PREPARING") ? null : 101L
        );

        when(orderSupportTool.getOrderDetails(1L, customerEmail))
                .thenReturn(order);

        when(geminiClient.generateAnswer(question, order))
                .thenReturn("Your order status is " + status);

        SupportRequest request = new SupportRequest(
                1L,
                question
        );

        SupportResponse response = supportService.ask(
                customerEmail,
                request
        );

        assertEquals(1L, response.orderId());

        assertEquals(
                "Your order status is " + status,
                response.answer()
        );

        // Verify the database tool was called for the correct customer.
        verify(orderSupportTool)
                .getOrderDetails(1L, customerEmail);

        // Verify Gemini received the real database data.
        verify(geminiClient)
                .generateAnswer(question, order);
    }

    @ParameterizedTest
    @CsvSource({
            "CREATED,AWAITING_PAYMENT",
            "PAYMENT_PENDING,AWAITING_PAYMENT",
            "CONFIRMED,AWAITING_PREPARATION",
            "PREPARING,FOOD_PREPARATION",
            "READY,AWAITING_RIDER_ASSIGNMENT",
            "ASSIGNED,AWAITING_PICKUP",
            "PICKED_UP,OUT_FOR_DELIVERY",
            "DELIVERED,DELIVERED",
            "CANCELLED,CANCELLED"
    })
    void shouldClassifyOrderStatusCorrectly(
            String status,
            String expectedDelayReason
    ) {

        String question = "Where is my order?";

        Map<String, Object> order = Map.of(
                "id", 1L,
                "status", status,
                "total", 499.00
        );

        when(orderSupportTool.getOrderDetails(1L, customerEmail))
                .thenReturn(order);

        when(geminiClient.generateAnswer(question, order))
                .thenReturn("Order status: " + status);

        SupportResponse response = supportService.ask(
                customerEmail,
                new SupportRequest(1L, question)
        );

        assertEquals(
                expectedDelayReason,
                response.delayReason()
        );
    }

    @Test
    void shouldNotCallGeminiWhenOrderLookupFails() {

        when(orderSupportTool.getOrderDetails(1L, customerEmail))
                .thenThrow(new IllegalArgumentException("Order not found"));

        SupportRequest request = new SupportRequest(
                1L,
                "Where is my order?"
        );

        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> supportService.ask(customerEmail, request)
        );

        verifyNoInteractions(geminiClient);
    }
}
