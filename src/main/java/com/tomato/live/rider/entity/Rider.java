
package com.tomato.live.rider.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "riders")
public class Rider {

    @Id
    private Long id;

    @Column(nullable = false)
    private int capacity;

    @Column(name = "active_orders", nullable = false)
    private int activeOrders;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RiderStatus status;

    private Double latitude;

    private Double longitude;

    @Column(name = "location_updated_at")
    private LocalDateTime locationUpdatedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public Rider() {}

    public Rider(Long id, int capacity) {

        this.id = id;
        this.capacity = capacity;
        this.activeOrders = 0;
        this.status = RiderStatus.OFFLINE;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getActiveOrders() {
        return activeOrders;
    }

    public RiderStatus getStatus() {
        return status;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public LocalDateTime getLocationUpdatedAt() {
        return locationUpdatedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public void setLocationUpdatedAt(LocalDateTime locationUpdatedAt) {
        this.locationUpdatedAt = locationUpdatedAt;
    }

    public void setStatus(RiderStatus status) {
        this.status = status;
    }
}
