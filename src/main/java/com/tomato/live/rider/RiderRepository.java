
package com.tomato.live.rider;

import com.tomato.live.rider.entity.Rider;
import com.tomato.live.rider.entity.RiderStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RiderRepository extends JpaRepository<Rider, Long> {

    // 1. Find riders by status
    List<Rider> findByStatus(RiderStatus status);


    // 2. Find nearby available riders using PostGIS
    @Query(value = """
        SELECT id
        FROM riders
        WHERE status = 'AVAILABLE'
          AND active_orders < capacity
          AND latitude IS NOT NULL
          AND longitude IS NOT NULL
          AND ST_DWithin(
              ST_SetSRID(
                  ST_MakePoint(longitude, latitude), 4326
              )::geography,
              ST_SetSRID(
                  ST_MakePoint(:longitude, :latitude), 4326
              )::geography,
              :radiusMeters
          )
        ORDER BY ST_Distance(
            ST_SetSRID(
                ST_MakePoint(longitude, latitude), 4326
            )::geography,
            ST_SetSRID(
                ST_MakePoint(:longitude, :latitude), 4326
            )::geography
        )
        """, nativeQuery = true)
    List<Long> findNearbyAvailableRiderIds(
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("radiusMeters") double radiusMeters
    );


    // 3. Accept a pending dispatch offer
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


    // 4. Assign rider to an order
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


    // 5. Atomically reserve rider capacity
    @Modifying
    @Query(value = """
        UPDATE riders
        SET active_orders = active_orders + 1,
            status = CASE
                WHEN active_orders + 1 >= capacity THEN 'BUSY'
                ELSE 'AVAILABLE'
            END
        WHERE id = :riderId
          AND active_orders < capacity
          AND status <> 'OFFLINE'
        """, nativeQuery = true)
    int reserveCapacity(
            @Param("riderId") Long riderId
    );


    // 6. Release rider capacity after delivery completion/cancellation
    @Modifying
    @Query(value = """
        UPDATE riders
        SET active_orders = GREATEST(active_orders - 1, 0),
            status = CASE
                WHEN GREATEST(active_orders - 1, 0) >= capacity
                    THEN 'BUSY'
                ELSE 'AVAILABLE'
            END
        WHERE id = :riderId
          AND status <> 'OFFLINE'
        """, nativeQuery = true)
    int releaseCapacity(
            @Param("riderId") Long riderId
    );
}
