package com.eventshop.orders.orders_service.domain.order.events;

import com.eventshop.messaging.core.primitives.Event;
import com.eventshop.orders.orders_service.domain.order.Order;
import com.eventshop.orders.orders_service.domain.order.OrderLine;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Evento de integracion Orders -> Inventory.
 * Representa la ORDEN COMPLETA (multi-linea).
 */
public class OrderPlacedEvent extends Event {

    private UUID orderId;
    private UUID userId;
    private List<Line> lines;
    private BigDecimal totalAmount;

    // Constructor sin argumentos para Jackson / frameworks
    protected OrderPlacedEvent() {
        super();
    }

    // Constructor principal
    public OrderPlacedEvent(UUID orderId,
                            UUID userId,
                            List<Line> lines,
                            BigDecimal totalAmount) {
        super(); // deja que Message genere id y occurredOnUtc
        this.orderId = orderId;
        this.userId = userId;
        this.lines = lines;
        this.totalAmount = totalAmount;
    }

    // Factory para construir el evento a partir del aggregate Order
    public static OrderPlacedEvent from(Order order) {
        List<Line> lines = order.getLines()
                .stream()
                .map(OrderPlacedEvent::toLine)
                .collect(Collectors.toList());

        return new OrderPlacedEvent(
                order.getId(),
                order.getUserId(),
                lines,
                order.getTotalAmount()
        );
    }

    public UUID getOrderId() {
        return orderId;
    }

    public UUID getUserId() {
        return userId;
    }

    public List<Line> getLines() {
        return lines;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    // DTO interno para cada linea de la orden
    public static class Line {
        private String sku;
        private int quantity;
        private BigDecimal unitPrice;
        private BigDecimal lineTotal;

        protected Line() {
        }

        public Line(String sku,
                    int quantity,
                    BigDecimal unitPrice,
                    BigDecimal lineTotal) {
            this.sku = sku;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
            this.lineTotal = lineTotal;
        }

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
    }

    private static Line toLine(OrderLine line) {
        BigDecimal lineTotal = line.getLineTotal();
        return new Line(
                line.getSku(),
                line.getQuantity(),
                line.getUnitPrice(),
                lineTotal
        );
    }
}
