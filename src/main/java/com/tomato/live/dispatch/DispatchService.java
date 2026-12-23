package com.tomato.live.dispatch;

import com.tomato.live.dispatch.entity.DispatchJob;
import com.tomato.live.dispatch.entity.DispatchOffer;
import com.tomato.live.dispatch.entity.OfferStatus;
import com.tomato.live.order.Order;
import com.tomato.live.order.OrderRepository;
import com.tomato.live.order.OrderStatus;
import com.tomato.live.restaurant.RestaurantRepository;
import com.tomato.live.restaurant.entity.Restaurant;
import com.tomato.live.rider.RiderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.tomato.live.dispatch.dto.OfferResponse;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class DispatchService {

    private final DispatchJobRepository jobRepository;
    private final DispatchOfferRepository offerRepository;
    private final OrderRepository orderRepository;
    private final RiderRepository riderRepository;
    private final RestaurantRepository restaurantRepository;

    public DispatchService(
            DispatchJobRepository jobRepository,
            DispatchOfferRepository offerRepository,
            OrderRepository orderRepository,
            RiderRepository riderRepository,
            RestaurantRepository restaurantRepository
    ) {
        this.jobRepository = jobRepository;
        this.offerRepository = offerRepository;
        this.orderRepository = orderRepository;
        this.riderRepository = riderRepository;
        this.restaurantRepository = restaurantRepository;
    }

    @Transactional
    public void enqueueOrder(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Order not found"));

        if (order.getStatus() != OrderStatus.READY) {
            throw new IllegalStateException(
                    "Only READY orders can be dispatched"
            );
        }

        if (order.getRestaurantId() == null) {
            throw new IllegalStateException(
                    "Order has no restaurant assigned"
            );
        }

        if (!jobRepository.existsByOrderId(orderId)) {
            jobRepository.save(new DispatchJob(orderId));
        }
    }

    @Transactional
    public boolean createOfferForNearestRider(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Order not found"));

        if (order.getStatus() != OrderStatus.READY) {
            return false;
        }

        if (order.getRiderId() != null) {
            return false;
        }

        Restaurant restaurant = restaurantRepository
                .findById(order.getRestaurantId())
                .orElseThrow(() ->
                        new IllegalStateException("Restaurant not found"));

        if (restaurant.getLatitude() == null ||
                restaurant.getLongitude() == null) {
            throw new IllegalStateException(
                    "Restaurant location is missing"
            );
        }

        // An order already accepted by a rider needs no new offer.
        if (offerRepository.existsByOrderIdAndStatus(
                orderId, OfferStatus.ACCEPTED)) {
            return false;
        }

        // Get riders within 5 km, ordered by distance.
        List<Long> nearbyRiderIds =
                riderRepository.findNearbyAvailableRiderIds(
                        restaurant.getLatitude(),
                        restaurant.getLongitude(),
                        5000
                );

        for (Long riderId : nearbyRiderIds) {

            if (offerRepository.existsByOrderIdAndRiderId(
                    orderId, riderId)) {
                continue;
            }

            offerRepository.save(
                    new DispatchOffer(orderId, riderId)
            );

            return true;
        }

        return false;
    }
    @Transactional(readOnly = true)
    public List<OfferResponse> getPendingOffers(Long riderId) {
        return offerRepository
                .findByRiderIdAndStatus(riderId, OfferStatus.PENDING)
                .stream()
                .filter(offer ->
                        offer.getExpiresAt().isAfter(
                                java.time.LocalDateTime.now()
                        )
                )
                .map(OfferResponse::from)
                .toList();
    }

    @Transactional
    public OfferResponse acceptOffer(Long riderId, Long offerId) {

        DispatchOffer offer = offerRepository
                .findByIdAndRiderId(offerId, riderId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Offer not found"));

        if (offer.getStatus() != OfferStatus.PENDING ||
                !offer.getExpiresAt().isAfter(
                        java.time.LocalDateTime.now())) {
            throw new IllegalStateException(
                    "Offer has expired or is no longer available"
            );
        }

        // Claim the order first. Only one rider can win.
        int assigned = orderRepository.assignRider(
                offer.getOrderId(), riderId
        );

        if (assigned == 0) {
            throw new IllegalStateException(
                    "Order has already been assigned"
            );
        }

        // Reserve one capacity slot for this rider.
        int reserved = riderRepository.reserveCapacity(riderId);

        if (reserved == 0) {
            throw new IllegalStateException(
                    "Rider has no available capacity"
            );
        }

        // Accept only if this offer is still pending and unexpired.
        int accepted = offerRepository.acceptPendingOffer(
                offerId, riderId
        );

        if (accepted == 0) {
            throw new IllegalStateException(
                    "Offer has expired or has already been accepted"
            );
        }
        offer.setStatus(OfferStatus.ACCEPTED);

        // Other offers for this order are no longer usable.
        offerRepository.expireOtherPendingOffers(
                offer.getOrderId(), offerId
        );

        return OfferResponse.from(
                offerRepository.findById(offerId).orElseThrow()
        );
    }
    @Transactional
    public void retryExpiredOffers() {

        List<Long> orderIds =
                offerRepository.findOrderIdsWithExpiredOffers();

        offerRepository.expireAllExpiredOffers();

        for (Long orderId : orderIds) {
            createOfferForNearestRider(orderId);
        }
    }
}