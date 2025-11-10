package com.eventshop.orders.orders_service.domain.order.events;

import com.eventshop.messaging.core.primitives.Event;
import com.eventshop.orders.orders_service.domain.order.Order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Evento Orders -> otros servicios cuando el pago de la orden
 * fue exitoso.
 */
public class OrderPaidEvent extends Event {

    private UUID orderId;
    private UUID userId;
    private BigDecimal totalAmount;
    private String paymentId;
    private String provider;
    private Instant paidAtUtc;

    protected OrderPaidEvent() {
        super();
    }

    public OrderPaidEvent(UUID orderId,
                          UUID userId,
                          BigDecimal totalAmount,
                          String paymentId,
                          String provider,
                          Instant paidAtUtc) {
        super();
        this.orderId = orderId;
        this.userId = userId;
        this.totalAmount = totalAmount;
        this.paymentId = paymentId;
        this.provider = provider;
        this.paidAtUtc = paidAtUtc;
    }

    public static OrderPaidEvent from(Order order,
                                      String paymentId,
                                      String provider,
                                      Instant paidAtUtc) {
        return new OrderPaidEvent(
                order.getId(),
                order.getUserId(),
                order.getTotalAmount(),
                paymentId,
                provider,
                paidAtUtc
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

    public String getPaymentId() {
        return paymentId;
    }

    public String getProvider() {
        return provider;
    }

    public Instant getPaidAtUtc() {
        return paidAtUtc;
    }
}
