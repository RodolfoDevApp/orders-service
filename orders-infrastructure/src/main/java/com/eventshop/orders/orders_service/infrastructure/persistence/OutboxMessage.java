package com.eventshop.orders.orders_service.infrastructure.persistence;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "outbox_messages")
public class OutboxMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 512)
    private String type;

    @Lob
    @Column(nullable = false)
    private String payloadJson;

    @Column(nullable = false)
    private Instant occurredAtUtc;

    private Instant processedAtUtc;

    @Column(nullable = false)
    private int retryCount;

    public UUID getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getPayloadJson() {
        return payloadJson;
    }

    public Instant getOccurredAtUtc() {
        return occurredAtUtc;
    }

    public Instant getProcessedAtUtc() {
        return processedAtUtc;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setPayloadJson(String payloadJson) {
        this.payloadJson = payloadJson;
    }

    public void setOccurredAtUtc(Instant occurredAtUtc) {
        this.occurredAtUtc = occurredAtUtc;
    }

    public void setProcessedAtUtc(Instant processedAtUtc) {
        this.processedAtUtc = processedAtUtc;
    }

    public void setRetryCount(int retryCount) {
        this.retryCount = retryCount;
    }
}
