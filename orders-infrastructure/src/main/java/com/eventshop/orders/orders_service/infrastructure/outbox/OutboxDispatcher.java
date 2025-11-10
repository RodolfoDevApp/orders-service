package com.eventshop.orders.orders_service.infrastructure.outbox;

import com.eventshop.messaging.core.abstractions.EventBus;
import com.eventshop.messaging.core.primitives.Event;
import com.eventshop.orders.orders_service.infrastructure.persistence.OutboxMessage;
import com.eventshop.orders.orders_service.infrastructure.persistence.OutboxMessageRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class OutboxDispatcher {

    private static final Logger log = LoggerFactory.getLogger(OutboxDispatcher.class);

    private final OutboxMessageRepository outboxRepo;
    private final EventBus eventBus;
    private final ObjectMapper objectMapper;
    private final MeterRegistry meterRegistry;

    private final int maxRetryCount;
    private final int batchSize;

    public OutboxDispatcher(OutboxMessageRepository outboxRepo,
                            EventBus eventBus,
                            ObjectMapper objectMapper,
                            MeterRegistry meterRegistry,
                            OutboxDispatcherProperties properties) {
        this.outboxRepo = outboxRepo;
        this.eventBus = eventBus;
        this.objectMapper = objectMapper;
        this.meterRegistry = meterRegistry;
        this.maxRetryCount = properties.maxRetryCount();
        this.batchSize = properties.batchSize();
    }

    @Transactional
    public int dispatchPendingMessages() {
        long start = System.nanoTime();

        List<OutboxMessage> batch =
                outboxRepo.findTop100ByProcessedAtUtcIsNullAndRetryCountLessThanOrderByOccurredAtUtcAsc(
                        maxRetryCount);

        if (batch.isEmpty()) {
            return 0;
        }

        int processed = 0;

        for (OutboxMessage msg : batch.stream().limit(batchSize).toList()) {
            try {
                Class<?> clazz = Class.forName(msg.getType());
                Object obj = objectMapper.readValue(msg.getPayloadJson(), clazz);

                if (!(obj instanceof Event event)) {
                    log.warn("Outbox message {} type {} is not an Event", msg.getId(), msg.getType());
                    msg.setProcessedAtUtc(Instant.now());
                    continue;
                }

                eventBus.publishAsync(event).get(5, TimeUnit.SECONDS);

                msg.setProcessedAtUtc(Instant.now());
                processed++;
            } catch (Exception ex) {
                log.warn("Failed to dispatch outbox message {} type {}: {}",
                        msg.getId(), msg.getType(), ex.getMessage());

                msg.setRetryCount(msg.getRetryCount() + 1);
                // Dejamos processedAtUtc en null para reintentar en el siguiente ciclo
            }
        }

        long duration = System.nanoTime() - start;
        meterRegistry.timer("outbox.dispatch.duration").record(duration, TimeUnit.NANOSECONDS);
        meterRegistry.counter("outbox.dispatch.processed").increment(processed);
        meterRegistry.counter("outbox.dispatch.batch").increment();

        return processed;
    }
}
