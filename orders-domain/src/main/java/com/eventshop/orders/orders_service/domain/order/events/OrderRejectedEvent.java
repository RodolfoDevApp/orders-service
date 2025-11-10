package com.eventshop.orders.orders_service.domain.order.events;

import com.eventshop.messaging.core.primitives.Event;
import com.eventshop.orders.orders_service.domain.order.Order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Evento Orders -> otros servicios cuando la orden es rechazada
 * (ejemplo: falta de stock, fallo de pago).
 */
public class OrderRejectedEvent extends Event {

    private UUID orderId;
    private UUID userId;
    private BigDecimal totalAmount;
    private String reasonCode;
    private String reasonDetail;
    private Instant rejectedAtUtc;

    protected OrderRejectedEvent() {
        super();
    }

    public OrderRejectedEvent(UUID orderId,
                              UUID userId,
                              BigDecimal totalAmount,
                              String reasonCode,
                              String reasonDetail,
                              Instant rejectedAtUtc) {
        super();
        this.orderId = orderId;
        this.userId = userId;
        this.totalAmount = totalAmount;
        this.reasonCode = reasonCode;
        this.reasonDetail = reasonDetail;
        this.rejectedAtUtc = rejectedAtUtc;
    }

    public static OrderRejectedEvent from(Order order,
                                          String reasonCode,
                                          String reasonDetail) {
        return new OrderRejectedEvent(
                order.getId(),
                order.getUserId(),
                order.getTotalAmount(),
                reasonCode,
                reasonDetail,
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

    public String getReasonCode() {
        return reasonCode;
    }

    public String getReasonDetail() {
        return reasonDetail;
    }

    public Instant getRejectedAtUtc() {
        return rejectedAtUtc;
    }
}
