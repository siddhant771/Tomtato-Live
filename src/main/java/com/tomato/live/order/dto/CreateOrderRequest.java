package com.tomato.live.order.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateOrderRequest(

        @NotNull(message = "Total amount is required")
        @DecimalMin(value = "0.01", message = "Total must be greater than zero")
        BigDecimal total

) {
}