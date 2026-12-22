
package com.tomato.live.rider;

import com.tomato.live.rider.entity.Rider;
import com.tomato.live.rider.entity.RiderStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RiderRepository
        extends JpaRepository<Rider, Long> {

    List<Rider> findByStatus(RiderStatus status);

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
}
