
package com.tomato.live.order;

import com.tomato.live.dispatch.DispatchService;
import com.tomato.live.order.dto.CreateOrderRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final DispatchService dispatchService;

    public OrderService(OrderRepository orderRepository,DispatchService dispatchService) {
        this.orderRepository = orderRepository;
        this.dispatchService = dispatchService;

    }

    @Transactional
    public Order createOrder(
            CreateOrderRequest request,
            Long customerId,
            String idempotencyKey
    ) {

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException(
                    "Idempotency-Key is required"
            );
        }

        var existingOrder =
                orderRepository.findByCustomerIdAndIdempotencyKey(
                        customerId,
                        idempotencyKey
                );

        if (existingOrder.isPresent()) {

            Order order = existingOrder.get();

            if (order.getTotal().compareTo(request.total()) != 0) {
                throw new IllegalStateException(
                        "Idempotency key already used with different request"
                );
            }

            return order;
        }

        Order order = new Order(
                customerId,
                request.total(),
                idempotencyKey
        );

        return orderRepository.save(order);
    }

    public Order getOrder(Long orderId, Long customerId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Order not found")
                );

        if (!order.getCustomerId().equals(customerId)) {
            throw new IllegalArgumentException(
                    "You are not allowed to access this order"
            );
        }

        return order;
    }

    @Transactional
    public Order updateOrderStatus(
            Long orderId,
            OrderStatus newStatus
    ) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Order not found")
                );

        if (newStatus == null ||
                !order.getStatus().canTransitionTo(newStatus)) {

            throw new IllegalStateException(
                    "Invalid order status transition: "
                            + order.getStatus()
                            + " -> "
                            + newStatus
            );
        }
        if (order.getStatus() == OrderStatus.READY) {
            dispatchService.enqueueOrder(order.getId());
        }

        order.setStatus(newStatus);

        return orderRepository.save(order);
    }
}
