
package com.tomato.live.dispatch;

import com.tomato.live.dispatch.entity.DispatchJob;
import com.tomato.live.order.Order;
import com.tomato.live.order.OrderRepository;
import com.tomato.live.order.OrderStatus;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DispatchWorker {

    private final DispatchJobRepository jobRepository;
    private final DispatchService dispatchService;
    private final OrderRepository orderRepository;

    public DispatchWorker(
            DispatchJobRepository jobRepository,
            DispatchService dispatchService,
            OrderRepository orderRepository
    ) {
        this.jobRepository = jobRepository;
        this.dispatchService = dispatchService;
        this.orderRepository = orderRepository;
    }

    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void processPendingJob() {

        DispatchJob job = jobRepository
                .findNextPendingJob()
                .orElse(null);

        if (job == null) {
            return;
        }

        job.setStatus("PROCESSING");

        try {

            Order order = orderRepository
                    .findById(job.getOrderId())
                    .orElse(null);

            if (order == null
                    || order.getRiderId() != null
                    || order.getStatus() != OrderStatus.READY) {

                job.setStatus("COMPLETED");
                return;
            }

            boolean offerCreated =
                    dispatchService.createOfferForNearestRider(
                            job.getOrderId()
                    );

            if (offerCreated) {
                job.setStatus("COMPLETED");
            } else {
                job.scheduleRetry();
            }

        } catch (Exception exception) {

            job.scheduleRetry();
        }
    }
}
