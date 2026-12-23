
package com.tomato.live.dispatch;

import com.tomato.live.dispatch.entity.DispatchOffer;
import com.tomato.live.dispatch.entity.OfferStatus;
import com.tomato.live.order.OrderRepository;
import com.tomato.live.rider.RiderRepository;
import com.tomato.live.restaurant.RestaurantRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OfferAcceptanceConcurrencyTest {

    @Mock
    private DispatchJobRepository jobRepository;

    @Mock
    private DispatchOfferRepository offerRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private RiderRepository riderRepository;

    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private DispatchService dispatchService;

    @Test
    void onlyOneRiderShouldAcceptTheSameOffer() throws Exception {

        DispatchOffer offer = mock(DispatchOffer.class);

        CountDownLatch startSignal = new CountDownLatch(1);

        // Simulates atomic database assignment.
        AtomicBoolean orderAssigned = new AtomicBoolean(false);

        when(offerRepository.findByIdAndRiderId(1L, 101L))
                .thenReturn(Optional.of(offer));

        when(offerRepository.findByIdAndRiderId(1L, 102L))
                .thenReturn(Optional.of(offer));

        when(offer.getStatus())
                .thenReturn(OfferStatus.PENDING);

        when(offer.getExpiresAt())
                .thenReturn(LocalDateTime.now().plusSeconds(60));

        // Only the first rider can assign the order.
        when(orderRepository.assignRider(anyLong(), anyLong()))
                .thenAnswer(invocation ->
                        orderAssigned.compareAndSet(false, true) ? 1 : 0
                );

        when(riderRepository.reserveCapacity(anyLong()))
                .thenReturn(1);

        when(offerRepository.acceptPendingOffer(anyLong(), anyLong()))
                .thenReturn(1);

        when(offerRepository.findById(1L))
                .thenReturn(Optional.of(offer));

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        try {

            Future<Boolean> rider101 = executor.submit(() -> {

                startSignal.await();

                try {
                    dispatchService.acceptOffer(101L, 1L);
                    return true;
                } catch (Exception exception) {
                    return false;
                }
            });

            Future<Boolean> rider102 = executor.submit(() -> {

                startSignal.await();

                try {
                    dispatchService.acceptOffer(102L, 1L);
                    return true;
                } catch (Exception exception) {
                    return false;
                }
            });

            // Release both requests together.
            startSignal.countDown();

            boolean firstResult = rider101.get();
            boolean secondResult = rider102.get();

            // Exactly one rider must succeed.
            assertTrue(
                    firstResult ^ secondResult,
                    "Exactly one rider should accept the offer"
            );

            // Only one order assignment should succeed.
            assertTrue(orderAssigned.get());

            verify(orderRepository, times(2))
                    .assignRider(anyLong(), anyLong());

            verify(riderRepository, times(1))
                    .reserveCapacity(anyLong());

            verify(offerRepository, times(1))
                    .acceptPendingOffer(anyLong(), anyLong());

        } finally {
            executor.shutdownNow();
        }
    }
}
