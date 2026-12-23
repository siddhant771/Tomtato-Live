package com.tomato.live.dispatch;

import com.tomato.live.dispatch.entity.DispatchOffer;
import com.tomato.live.dispatch.entity.OfferStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DispatchOfferRepository
        extends JpaRepository<DispatchOffer, Long> {

    List<DispatchOffer> findByRiderIdAndStatus(
            Long riderId,
            OfferStatus status
    );

    Optional<DispatchOffer> findByIdAndRiderId(
            Long id,
            Long riderId
    );

    boolean existsByOrderIdAndStatus(
            Long orderId,
            OfferStatus status
    );
    boolean existsByOrderIdAndRiderId(Long orderId, Long riderId);
    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query(value = """
    UPDATE dispatch_offers
    SET status = 'EXPIRED',
        responded_at = CURRENT_TIMESTAMP
    WHERE order_id = :orderId
      AND id <> :acceptedOfferId
      AND status = 'PENDING'
    """, nativeQuery = true)
    int expireOtherPendingOffers(
            @org.springframework.data.repository.query.Param("orderId")
            Long orderId,
            @org.springframework.data.repository.query.Param("acceptedOfferId")
            Long acceptedOfferId
    );
    @org.springframework.data.jpa.repository.Query(value = """
    SELECT DISTINCT order_id
    FROM dispatch_offers
    WHERE status = 'PENDING'
      AND expires_at <= CURRENT_TIMESTAMP
    """, nativeQuery = true)
    List<Long> findOrderIdsWithExpiredOffers();
    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query(value = """
    UPDATE dispatch_offers
    SET status = 'EXPIRED',
        responded_at = CURRENT_TIMESTAMP
    WHERE status = 'PENDING'
      AND expires_at <= CURRENT_TIMESTAMP
    """, nativeQuery = true)
    int expireAllExpiredOffers();
    @Modifying
    @Query(value = """
    UPDATE dispatch_offers
    SET status = 'ACCEPTED',
        responded_at = CURRENT_TIMESTAMP
    WHERE id = :offerId
      AND rider_id = :riderId
      AND status = 'PENDING'
      AND expires_at > CURRENT_TIMESTAMP
    """, nativeQuery = true)
    int acceptPendingOffer(
            @Param("offerId") Long offerId,
            @Param("riderId") Long riderId
    );
}