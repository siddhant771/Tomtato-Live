
package com.tomato.live.support.dto;

public record SupportResponse(
        Long orderId,
        String answer,
        String delayReason
) {
}
