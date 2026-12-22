
package com.tomato.live.rider;

import com.tomato.live.auth.UserRepository;
import com.tomato.live.auth.entity.User;
import com.tomato.live.auth.entity.UserRole;

import com.tomato.live.rider.dto.UpdateLocationRequest;
import com.tomato.live.rider.entity.Rider;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/riders")
public class RiderController {

    private final RiderLocationService riderLocationService;
    private final UserRepository userRepository;

    public RiderController(
            RiderLocationService riderLocationService,
            UserRepository userRepository
    ) {
        this.riderLocationService = riderLocationService;
        this.userRepository = userRepository;
    }

    @PostMapping("/{id}/location")
    @ResponseStatus(HttpStatus.OK)
    public Map<String, Object> updateLocation(

            @PathVariable Long id,

            @Valid @RequestBody UpdateLocationRequest request,

            Authentication authentication
    ) {

        User user = userRepository.findByEmail(
                authentication.getName()
        ).orElseThrow(() ->
                new IllegalArgumentException("User not found")
        );

        if (user.getRole() != UserRole.RIDER ||
                !user.getId().equals(id)) {

            throw new IllegalArgumentException(
                    "Only the specified rider can update their location"
            );
        }

        Rider rider = riderLocationService.updateLocation(
                id,
                request
        );

        return Map.of(
                "riderId", rider.getId(),
                "latitude", rider.getLatitude(),
                "longitude", rider.getLongitude(),
                "updatedAt", rider.getLocationUpdatedAt()
        );
    }
}
