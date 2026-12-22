
package com.tomato.live.order;

public enum OrderStatus {

    CREATED,
    PAYMENT_PENDING,
    CONFIRMED,
    PREPARING,
    READY,
    ASSIGNED,
    PICKED_UP,
    DELIVERED,
    CANCELLED;

    public boolean canTransitionTo(OrderStatus nextStatus) {

        return switch (this) {

            case CREATED ->
                    nextStatus == CONFIRMED ||
                            nextStatus == PAYMENT_PENDING ||
                            nextStatus == CANCELLED;

            case PAYMENT_PENDING ->
                    nextStatus == CONFIRMED ||
                            nextStatus == CANCELLED;

            case CONFIRMED ->
                    nextStatus == PREPARING ||
                            nextStatus == CANCELLED;

            case PREPARING ->
                    nextStatus == READY ||
                            nextStatus == CANCELLED;

            case READY ->
                    nextStatus == ASSIGNED ||
                            nextStatus == CANCELLED;

            case ASSIGNED ->
                    nextStatus == PICKED_UP ||
                            nextStatus == CANCELLED;

            case PICKED_UP ->
                    nextStatus == DELIVERED;

            case DELIVERED, CANCELLED -> false;
        };
    }
}
