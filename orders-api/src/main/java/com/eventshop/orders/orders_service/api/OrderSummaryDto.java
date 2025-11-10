package com.eventshop.orders.orders_service.api;

import com.eventshop.orders.orders_service.domain.order.Order;
import com.eventshop.orders.orders_service.domain.order.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class OrderSummaryDto {

    private UUID orderId;
    private UUID userId;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private Instant createdAt;

    public static OrderSummaryDto fromDomain(Order order) {
        OrderSummaryDto dto = new OrderSummaryDto();
        dto.orderId = order.getId();
        dto.userId = order.getUserId();
        dto.totalAmount = order.getTotalAmount();
        dto.status = order.getStatus();
        dto.createdAt = order.getCreatedAt();
        return dto;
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

    public OrderStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
