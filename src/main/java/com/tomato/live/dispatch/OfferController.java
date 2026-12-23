
package com.tomato.live.dispatch;


import com.tomato.live.auth.UserRepository;
import com.tomato.live.auth.entity.UserRole;
import com.tomato.live.dispatch.dto.OfferResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/riders/{riderId}/offers")
public class OfferController {

    private final DispatchService dispatchService;
    private final UserRepository userRepository;

    public OfferController(
            DispatchService dispatchService,
            UserRepository userRepository
    ) {
        this.dispatchService = dispatchService;
        this.userRepository = userRepository;
    }

    private void verifyRider(
            Long riderId,
            Authentication authentication
    ) {

        var user = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (!user.getId().equals(riderId)
                || user.getRole() != UserRole.RIDER) {

            throw new AccessDeniedException(
                    "You can only access your own rider offers"
            );
        }
    }

    // GET /api/riders/{riderId}/offers
    @GetMapping
    public ResponseEntity<List<OfferResponse>> getOffers(
            @PathVariable Long riderId,
            Authentication authentication
    ) {

        verifyRider(riderId, authentication);

        List<OfferResponse> offers =
                dispatchService.getPendingOffers(riderId);

        return ResponseEntity.ok(offers);
    }

    // POST /api/riders/{riderId}/offers/{offerId}/accept
    @PostMapping("/{offerId}/accept")
    public ResponseEntity<OfferResponse> acceptOffer(
            @PathVariable Long riderId,
            @PathVariable Long offerId,
            Authentication authentication
    ) {

        verifyRider(riderId, authentication);

        OfferResponse response =
                dispatchService.acceptOffer(riderId, offerId);

        return ResponseEntity.ok(response);
    }
}
