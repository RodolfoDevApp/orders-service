package com.eventshop.orders.orders_service.infrastructure.outbox;

import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OutboxDispatcherScheduler {

    private static final Logger log = LoggerFactory.getLogger(OutboxDispatcherScheduler.class);

    private final OutboxDispatcher dispatcher;
    private final OutboxDispatcherProperties properties;
    private final MeterRegistry meterRegistry;

    public OutboxDispatcherScheduler(OutboxDispatcher dispatcher,
                                     OutboxDispatcherProperties properties,
                                     MeterRegistry meterRegistry) {
        this.dispatcher = dispatcher;
        this.properties = properties;
        this.meterRegistry = meterRegistry;
    }

    @Scheduled(fixedDelayString = "${outbox.dispatcher.delay-ms:5000}")
    public void run() {
        try {
            int processed = dispatcher.dispatchPendingMessages();
            meterRegistry.counter("outbox.dispatch.processed.total").increment(processed);
            if (processed > 0) {
                log.info("Outbox dispatcher processed {} messages", processed);
            }
        } catch (Exception ex) {
            log.error("Outbox dispatcher cycle failed: {}", ex.getMessage(), ex);
            meterRegistry.counter("outbox.dispatch.errors").increment();
        }
    }
}
