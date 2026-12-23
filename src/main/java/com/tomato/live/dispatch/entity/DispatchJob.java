package com.tomato.live.dispatch.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "dispatch_jobs")
public class DispatchJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false, unique = true)
    private Long orderId;

    @Column(nullable = false)
    private String status = "PENDING";

    @Column(nullable = false)
    private int attempts = 0;

    @Column(name = "available_at", nullable = false)
    private LocalDateTime availableAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected DispatchJob() {}

    public DispatchJob(Long orderId) {
        this.orderId = orderId;
        this.status = "PENDING";
        this.attempts = 0;
        this.availableAt = LocalDateTime.now();
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getStatus() {
        return status;
    }

    public int getAttempts() {
        return attempts;
    }

    public LocalDateTime getAvailableAt() {
        return availableAt;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void incrementAttempts() {
        this.attempts++;
    }

    public void setAvailableAt(LocalDateTime availableAt) {
        this.availableAt = availableAt;
    }
    public void scheduleRetry() {
        this.attempts++;
        this.status = this.attempts >= 10 ? "FAILED" : "PENDING";
        this.availableAt = LocalDateTime.now().plusSeconds(15);
    }
}