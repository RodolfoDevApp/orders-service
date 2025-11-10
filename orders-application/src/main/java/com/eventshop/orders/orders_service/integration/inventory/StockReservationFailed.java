package com.eventshop.orders.orders_service.integration.inventory;

import com.eventshop.messaging.core.primitives.Event;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public class StockReservationFailed extends Event {

    private UUID orderId;
    private UUID userId;
    private String reason;
    private Instant failedAtUtc;

    public StockReservationFailed() {
        super();
    }

    public UUID getOrderId() {
        return orderId;
    }

    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Instant getFailedAtUtc() {
        return failedAtUtc;
    }

    public void setFailedAtUtc(Instant failedAtUtc) {
        this.failedAtUtc = failedAtUtc;
    }
}
