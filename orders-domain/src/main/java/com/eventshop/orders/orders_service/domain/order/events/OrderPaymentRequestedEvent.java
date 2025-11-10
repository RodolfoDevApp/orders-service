package com.eventshop.orders.orders_service.domain.order.events;

import com.eventshop.messaging.core.primitives.Event;
import com.eventshop.orders.orders_service.domain.order.Order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Evento Orders -> Payments para solicitar el cobro
 * de una orden cuyo stock ya fue reservado.
 */
public class OrderPaymentRequestedEvent extends Event {

    private UUID orderId;
    private UUID userId;
    private BigDecimal totalAmount;
    private Instant requestedAtUtc;

    protected OrderPaymentRequestedEvent() {
        super();
    }

    public OrderPaymentRequestedEvent(UUID orderId,
                                      UUID userId,
                                      BigDecimal totalAmount,
                                      Instant requestedAtUtc) {
        super();
        this.orderId = orderId;
        this.userId = userId;
        this.totalAmount = totalAmount;
        this.requestedAtUtc = requestedAtUtc;
    }

    public static OrderPaymentRequestedEvent from(Order order) {
        return new OrderPaymentRequestedEvent(
                order.getId(),
                order.getUserId(),
                order.getTotalAmount(),
                Instant.now()
        );
    }

    public UUID getOrderId() {
        return orderId;
    }

    public UUID getUserId() {
        return userId;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public Instant getRequestedAtUtc() {
        return requestedAtUtc;
    }
}
