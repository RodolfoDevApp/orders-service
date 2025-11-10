package com.eventshop.orders.orders_service.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface OutboxMessageRepository extends JpaRepository<OutboxMessage, UUID> {

    List<OutboxMessage> findTop100ByProcessedAtUtcIsNullAndRetryCountLessThanOrderByOccurredAtUtcAsc(
            int maxRetryCount
    );

    long countByProcessedAtUtcIsNullAndOccurredAtUtcBefore(Instant olderThan);
}
