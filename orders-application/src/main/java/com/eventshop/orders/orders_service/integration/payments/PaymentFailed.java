package com.eventshop.orders.orders_service.integration.payments;

import com.eventshop.messaging.core.primitives.Event;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PaymentFailed extends Event {

    private UUID orderId;
    private UUID userId;
    private String paymentId;
    private String failureReason;
    private BigDecimal amount;
    private Instant failedAtUtc;

    public PaymentFailed() {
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

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Instant getFailedAtUtc() {
        return failedAtUtc;
    }

    public void setFailedAtUtc(Instant failedAtUtc) {
        this.failedAtUtc = failedAtUtc;
    }
}
