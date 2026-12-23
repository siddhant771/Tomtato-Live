
package com.tomato.live.dispatch;

import com.tomato.live.dispatch.entity.DispatchJob;
import com.tomato.live.order.Order;
import com.tomato.live.order.OrderRepository;
import com.tomato.live.order.OrderStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class DispatchWorkerTest {

    @Mock
    private DispatchJobRepository jobRepository;

    @Mock
    private DispatchService dispatchService;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private DispatchWorker dispatchWorker;

    private DispatchJob job;

    @BeforeEach
    void setUp() {
        job = new DispatchJob(1L);
    }

    @Test
    void shouldCompleteJobWhenOfferIsCreated() {

        Order order = mock(Order.class);

        when(jobRepository.findNextPendingJob())
                .thenReturn(Optional.of(job));

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(order.getRiderId()).thenReturn(null);
        when(order.getStatus()).thenReturn(OrderStatus.READY);

        when(dispatchService.createOfferForNearestRider(1L))
                .thenReturn(true);

        dispatchWorker.processPendingJob();

        assertEquals("COMPLETED", job.getStatus());

        verify(dispatchService)
                .createOfferForNearestRider(1L);
    }

    @Test
    void shouldScheduleRetryWhenNoRiderIsAvailable() {

        Order order = mock(Order.class);

        when(jobRepository.findNextPendingJob())
                .thenReturn(Optional.of(job));

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(order.getRiderId()).thenReturn(null);
        when(order.getStatus()).thenReturn(OrderStatus.READY);

        when(dispatchService.createOfferForNearestRider(1L))
                .thenReturn(false);

        dispatchWorker.processPendingJob();

        assertEquals("PENDING", job.getStatus());
        assertEquals(1, job.getAttempts());
    }

    @Test
    void shouldCompleteJobWhenOrderIsNotReady() {

        Order order = mock(Order.class);

        when(jobRepository.findNextPendingJob())
                .thenReturn(Optional.of(job));

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(order.getStatus())
                .thenReturn(OrderStatus.PREPARING);

        dispatchWorker.processPendingJob();

        assertEquals("COMPLETED", job.getStatus());

        verify(dispatchService, never())
                .createOfferForNearestRider(anyLong());
    }

    @Test
    void shouldCompleteJobWhenOrderAlreadyHasRider() {

        Order order = mock(Order.class);

        when(jobRepository.findNextPendingJob())
                .thenReturn(Optional.of(job));

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(order.getRiderId()).thenReturn(101L);

        dispatchWorker.processPendingJob();

        assertEquals("COMPLETED", job.getStatus());

        verify(dispatchService, never())
                .createOfferForNearestRider(anyLong());
    }

    @Test
    void shouldScheduleRetryWhenDispatchThrowsException() {

        Order order = mock(Order.class);

        when(jobRepository.findNextPendingJob())
                .thenReturn(Optional.of(job));

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(order.getStatus()).thenReturn(OrderStatus.READY);
        when(order.getRiderId()).thenReturn(null);

        when(dispatchService.createOfferForNearestRider(1L))
                .thenThrow(new RuntimeException("Database error"));

        dispatchWorker.processPendingJob();

        assertEquals("PENDING", job.getStatus());
        assertEquals(1, job.getAttempts());
    }

    @Test
    void shouldDoNothingWhenNoPendingJobExists() {

        when(jobRepository.findNextPendingJob())
                .thenReturn(Optional.empty());

        dispatchWorker.processPendingJob();

        verifyNoInteractions(orderRepository, dispatchService);
    }
}
