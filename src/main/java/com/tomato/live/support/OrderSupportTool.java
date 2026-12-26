
package com.tomato.live.support;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class OrderSupportTool {

    private final JdbcTemplate jdbcTemplate;

    public OrderSupportTool(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Map<String, Object> getOrderDetails(
            Long orderId,
            String customerEmail
    ) {

        var results = jdbcTemplate.queryForList("""
            SELECT
                o.id,
                o.status,
                o.total,
                o.rider_id,
                o.created_at
            FROM orders o
            JOIN users u ON u.id = o.customer_id
            WHERE o.id = ?
              AND u.email = ?
            """,
                orderId,
                customerEmail
        );

        if (results.isEmpty()) {
            throw new IllegalArgumentException(
                    "Order not found"
            );
        }

        return results.getFirst();
    }
}
