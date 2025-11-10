package com.eventshop.orders.orders_service.api;

import com.eventshop.orders.orders_service.domain.order.Order;
import com.eventshop.orders.orders_service.domain.order.OrderLine;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class OrderDetailDto {

    private UUID orderId;
    private UUID userId;
    private String status;
    private BigDecimal totalAmount;
    private Instant createdAt;
    private List<OrderLineDto> lines;

    public UUID getOrderId() {
        return orderId;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<OrderLineDto> getLines() {
        return lines;
    }

    public static OrderDetailDto fromDomain(Order order) {
        OrderDetailDto dto = new OrderDetailDto();
        dto.orderId = order.getId();
        dto.userId = order.getUserId();
        dto.status = order.getStatus().name();
        dto.totalAmount = order.getTotalAmount();
        dto.createdAt = order.getCreatedAt();
        dto.lines = order.getLines()
                .stream()
                .map(OrderLineDto::fromDomain)
                .collect(Collectors.toList());
        return dto;
    }

    public static class OrderLineDto {

        private String sku;
        private int quantity;
        private BigDecimal unitPrice;
        private BigDecimal lineTotal;

        public String getSku() {
            return sku;
        }

        public int getQuantity() {
            return quantity;
        }

        public BigDecimal getUnitPrice() {
            return unitPrice;
        }

        public BigDecimal getLineTotal() {
            return lineTotal;
        }

        public static OrderLineDto fromDomain(OrderLine line) {
            OrderLineDto dto = new OrderLineDto();
            dto.sku = line.getSku();
            dto.quantity = line.getQuantity();
            dto.unitPrice = line.getUnitPrice();
            dto.lineTotal = line.getLineTotal();
            return dto;
        }
    }
}
