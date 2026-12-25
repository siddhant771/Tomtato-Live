
package com.tomato.live.order;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByCustomerIdAndIdempotencyKey(
            Long customerId,
            String idempotencyKey
    );

    @Modifying
    @Query(value = """
        UPDATE orders
        SET rider_id = :riderId,
            status = 'ASSIGNED'
        WHERE id = :orderId
          AND status = 'READY'
          AND rider_id IS NULL
        """, nativeQuery = true)
    int assignRider(
            @Param("orderId") Long orderId,
            @Param("riderId") Long riderId
    );

    @Modifying
    @Query(value = """
    UPDATE orders
    SET status = 'CONFIRMED'
    WHERE id = :orderId
      AND status IN ('CREATED', 'PAYMENT_PENDING')
    """, nativeQuery = true)
    int confirmPayment(@Param("orderId") Long orderId);

}
