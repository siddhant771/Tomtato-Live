
package com.tomato.live.rider;

import com.tomato.live.rider.dto.UpdateLocationRequest;
import com.tomato.live.rider.entity.Rider;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class RiderLocationService {

    private final RiderRepository riderRepository;

    public RiderLocationService(RiderRepository riderRepository) {
        this.riderRepository = riderRepository;
    }

    @Transactional
    public Rider updateLocation(
            Long riderId,
            UpdateLocationRequest request
    ) {

        Rider rider = riderRepository.findById(riderId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Rider not found")
                );

        rider.setLatitude(request.latitude());

        rider.setLongitude(request.longitude());

        rider.setLocationUpdatedAt(LocalDateTime.now());

        return riderRepository.save(rider);
    }
}
