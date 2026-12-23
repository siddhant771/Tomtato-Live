package com.tomato.live.dispatch;

import com.tomato.live.dispatch.entity.DispatchJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface DispatchJobRepository extends JpaRepository<DispatchJob, Long> {

    @Query(value = """
        SELECT *
        FROM dispatch_jobs
        WHERE status = 'PENDING'
          AND available_at <= CURRENT_TIMESTAMP
        ORDER BY created_at
        LIMIT 1
        FOR UPDATE SKIP LOCKED
        """, nativeQuery = true)
    Optional<DispatchJob> findNextPendingJob();

    boolean existsByOrderId(Long orderId);
}