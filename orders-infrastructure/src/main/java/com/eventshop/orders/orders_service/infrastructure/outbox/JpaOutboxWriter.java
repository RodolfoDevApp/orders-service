package com.eventshop.orders.orders_service.infrastructure.outbox;

import com.eventshop.messaging.core.primitives.Event;
import com.eventshop.orders.orders_service.application.outbox.OutboxWriter;
import com.eventshop.orders.orders_service.infrastructure.persistence.OutboxMessage;
import com.eventshop.orders.orders_service.infrastructure.persistence.OutboxMessageRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class JpaOutboxWriter implements OutboxWriter {

    private final OutboxMessageRepository outboxRepo;
    private final ObjectMapper objectMapper;

    public JpaOutboxWriter(OutboxMessageRepository outboxRepo,
                           ObjectMapper objectMapper) {
        this.outboxRepo = outboxRepo;
        this.objectMapper = objectMapper;
    }

    @Override
    public void enqueue(Event event) {
        String payloadJson;
        try {
            payloadJson = objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            // Si no podemos serializar, es un error de programación:
            throw new IllegalStateException("Failed to serialize event for outbox: " +
                    event.getClass().getName(), e);
        }

        OutboxMessage msg = new OutboxMessage();
        msg.setType(event.getClass().getName());
        msg.setPayloadJson(payloadJson);
        msg.setOccurredAtUtc(Instant.now());
        msg.setRetryCount(0);

        outboxRepo.save(msg);
        // El commit lo hace la transacción del caso de uso.
    }
}
