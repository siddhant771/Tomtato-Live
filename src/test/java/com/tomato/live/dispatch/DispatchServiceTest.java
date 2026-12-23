
package com.tomato.live.dispatch;

import com.tomato.live.dispatch.entity.DispatchJob;
import com.tomato.live.dispatch.entity.DispatchOffer;
import com.tomato.live.dispatch.entity.OfferStatus;
import com.tomato.live.order.Order;
import com.tomato.live.order.OrderRepository;
import com.tomato.live.order.OrderStatus;
import com.tomato.live.rider.RiderRepository;
import com.tomato.live.restaurant.entity.Restaurant;
import com.tomato.live.restaurant.RestaurantRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DispatchServiceTest {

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
    void shouldCreateDispatchJobForReadyOrder() {

        Order order = mock(Order.class);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(order.getStatus())
                .thenReturn(OrderStatus.READY);

        when(order.getRestaurantId())
                .thenReturn(10L);

        when(jobRepository.existsByOrderId(1L))
                .thenReturn(false);

        dispatchService.enqueueOrder(1L);

        verify(jobRepository).save(any(DispatchJob.class));
    }

    @Test
    void shouldNotCreateDuplicateDispatchJob() {

        Order order = mock(Order.class);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(order.getStatus())
                .thenReturn(OrderStatus.READY);

        when(order.getRestaurantId())
                .thenReturn(10L);

        when(jobRepository.existsByOrderId(1L))
                .thenReturn(true);

        dispatchService.enqueueOrder(1L);

        verify(jobRepository, never())
                .save(any(DispatchJob.class));
    }

    @Test
    void shouldNotCreateOfferWhenOrderIsNotReady() {

        Order order = mock(Order.class);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(order.getStatus())
                .thenReturn(OrderStatus.PREPARING);

        boolean result =
                dispatchService.createOfferForNearestRider(1L);

        assertFalse(result);

        verifyNoInteractions(restaurantRepository);

        verify(offerRepository, never())
                .save(any(DispatchOffer.class));
    }

    @Test
    void shouldCreateOfferForNearestAvailableRider() {

        Order order = mock(Order.class);
        Restaurant restaurant = mock(Restaurant.class);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(order.getStatus())
                .thenReturn(OrderStatus.READY);

        when(order.getRiderId())
                .thenReturn(null);

        when(order.getRestaurantId())
                .thenReturn(10L);

        when(restaurantRepository.findById(10L))
                .thenReturn(Optional.of(restaurant));

        when(restaurant.getLatitude())
                .thenReturn(26.4499);

        when(restaurant.getLongitude())
                .thenReturn(80.3319);

        when(offerRepository.existsByOrderIdAndStatus(
                1L, OfferStatus.ACCEPTED))
                .thenReturn(false);

        when(riderRepository.findNearbyAvailableRiderIds(
                26.4499, 80.3319, 5000))
                .thenReturn(List.of(101L));

        when(offerRepository.existsByOrderIdAndRiderId(1L, 101L))
                .thenReturn(false);

        boolean result =
                dispatchService.createOfferForNearestRider(1L);

        assertTrue(result);

        verify(offerRepository).save(any(DispatchOffer.class));
    }

    @Test
    void shouldNotCreateOfferWhenNoNearbyRiderExists() {

        Order order = mock(Order.class);
        Restaurant restaurant = mock(Restaurant.class);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(order.getStatus())
                .thenReturn(OrderStatus.READY);

        when(order.getRiderId())
                .thenReturn(null);

        when(order.getRestaurantId())
                .thenReturn(10L);

        when(restaurantRepository.findById(10L))
                .thenReturn(Optional.of(restaurant));

        when(restaurant.getLatitude())
                .thenReturn(26.4499);

        when(restaurant.getLongitude())
                .thenReturn(80.3319);

        when(offerRepository.existsByOrderIdAndStatus(
                1L, OfferStatus.ACCEPTED))
                .thenReturn(false);

        when(riderRepository.findNearbyAvailableRiderIds(
                26.4499, 80.3319, 5000))
                .thenReturn(List.of());

        boolean result =
                dispatchService.createOfferForNearestRider(1L);

        assertFalse(result);

        verify(offerRepository, never())
                .save(any(DispatchOffer.class));
    }
}
