
package com.tomato.live.payment.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_events")
public class PaymentEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "provider_event_id",
            nullable = false,
            unique = true)
    private String providerEventId;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "event_type", nullable = false)
    private String eventType;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(name = "received_at")
    private LocalDateTime receivedAt;

    protected PaymentEvent() {
    }

    public PaymentEvent(
            String providerEventId,
            Long orderId,
            String eventType,
            BigDecimal amount
    ) {
        this.providerEventId = providerEventId;
        this.orderId = orderId;
        this.eventType = eventType;
        this.amount = amount;
        this.receivedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getProviderEventId() {
        return providerEventId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getEventType() {
        return eventType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDateTime getReceivedAt() {
        return receivedAt;
    }
}
