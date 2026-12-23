package com.tomato.live.dispatch.dto;

import com.tomato.live.dispatch.entity.DispatchOffer;
import com.tomato.live.dispatch.entity.OfferStatus;

import java.time.LocalDateTime;

public record OfferResponse(
        Long offerId,
        Long orderId,
        OfferStatus status,
        LocalDateTime expiresAt
) {
    public static OfferResponse from(DispatchOffer offer) {
        return new OfferResponse(
                offer.getId(),
                offer.getOrderId(),
                offer.getStatus(),
                offer.getExpiresAt()
        );
    }
}