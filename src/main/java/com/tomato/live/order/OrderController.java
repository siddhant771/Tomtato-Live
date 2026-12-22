
package com.tomato.live.order;

import com.tomato.live.auth.UserRepository;
import com.tomato.live.auth.entity.User;
import com.tomato.live.auth.entity.UserRole;
import com.tomato.live.order.dto.CreateOrderRequest;
import com.tomato.live.order.dto.UpdateOrderStatusRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserRepository userRepository;

    public OrderController(
            OrderService orderService,
            UserRepository userRepository
    ) {
        this.orderService = orderService;
        this.userRepository = userRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            org.springframework.security.core.Authentication authentication
    ) {

        User customer = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("Customer not found"));

        if (customer.getRole() != UserRole.CUSTOMER) {
            throw new IllegalArgumentException(
                    "Only customers can create orders"
            );
        }

        Order order = orderService.createOrder(
                request,
                customer.getId(),
                idempotencyKey
        );

        return Map.of(
                "id", order.getId(),
                "status", order.getStatus(),
                "total", order.getTotal()
        );
    }
    @GetMapping("/{id}")
    public Map<String, Object> getOrder(
            @PathVariable Long id,
            org.springframework.security.core.Authentication authentication
    ) {

        User customer = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("Customer not found"));

        Order order = orderService.getOrder(id, customer.getId());

        return Map.of(
                "id", order.getId(),
                "status", order.getStatus(),
                "total", order.getTotal(),
                "createdAt", order.getCreatedAt()
        );
    }
    @PostMapping("/{id}/status")
    public Map<String, Object> updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateOrderStatusRequest request,
            org.springframework.security.core.Authentication authentication
    ) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (user.getRole() != UserRole.RESTAURANT) {
            throw new IllegalArgumentException(
                    "Only restaurants can update order status"
            );
        }

        Order order = orderService.updateOrderStatus(id, request.status());

        return Map.of(
                "id", order.getId(),
                "status", order.getStatus(),
                "total", order.getTotal()
        );
    }
}
