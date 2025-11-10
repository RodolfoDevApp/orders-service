package com.eventshop.orders.orders_service.domain.order.events;

import com.eventshop.messaging.core.primitives.Event;
import com.eventshop.orders.orders_service.domain.order.Order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Evento de integracion Orders -> otros servicios
 * cuando una orden es cancelada (tipicamente por el usuario).
 */
public class OrderCancelledEvent extends Event {

    private UUID orderId;
    private UUID userId;
    private BigDecimal totalAmount;
    private Instant cancelledAtUtc;

    protected OrderCancelledEvent() {
        super();
    }

    public OrderCancelledEvent(UUID orderId,
                               UUID userId,
                               BigDecimal totalAmount,
                               Instant cancelledAtUtc) {
        super();
        this.orderId = orderId;
        this.userId = userId;
        this.totalAmount = totalAmount;
        this.cancelledAtUtc = cancelledAtUtc;
    }

    public static OrderCancelledEvent from(Order order) {
        return new OrderCancelledEvent(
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

    public Instant getCancelledAtUtc() {
        return cancelledAtUtc;
    }
}
