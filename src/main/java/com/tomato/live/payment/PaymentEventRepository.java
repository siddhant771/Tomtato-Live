
package com.tomato.live.payment;

import com.tomato.live.payment.entity.PaymentEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface PaymentEventRepository
        extends JpaRepository<PaymentEvent, Long> {

    @Modifying
    @Query(value = """
        INSERT INTO payment_events
            (provider_event_id, order_id, event_type, amount)
        VALUES
            (:eventId, :orderId, :eventType, :amount)
        ON CONFLICT (provider_event_id) DO NOTHING
        """, nativeQuery = true)
    int insertIfNotExists(
            @Param("eventId") String eventId,
            @Param("orderId") Long orderId,
            @Param("eventType") String eventType,
            @Param("amount") BigDecimal amount
    );
}
