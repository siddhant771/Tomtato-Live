
package com.tomato.live.rider;

import com.tomato.live.rider.entity.Rider;
import com.tomato.live.rider.entity.RiderStatus;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RiderService {

    private final RiderRepository riderRepository;

    public RiderService(RiderRepository riderRepository) {
        this.riderRepository = riderRepository;
    }

    public Rider getRider(Long riderId) {

        return riderRepository.findById(riderId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Rider not found")
                );
    }

    public List<Long> findNearbyAvailableRiders(
            double latitude,
            double longitude,
            double radiusMeters
    ) {

        return riderRepository.findNearbyAvailableRiderIds(
                latitude,
                longitude,
                radiusMeters
        );
    }
}
