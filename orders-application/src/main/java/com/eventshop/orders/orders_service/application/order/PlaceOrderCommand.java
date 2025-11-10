package com.eventshop.orders.orders_service.application.order;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class PlaceOrderCommand {

    private final UUID userId;
    private final List<Line> lines;

    public PlaceOrderCommand(UUID userId, List<Line> lines) {
        this.userId = Objects.requireNonNull(userId, "userId is required");
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one line");
        }
        this.lines = List.copyOf(lines);
    }

    public UUID getUserId() {
        return userId;
    }

    public List<Line> getLines() {
        return lines;
    }

    public static final class Line {
        private final String sku;
        private final int quantity;

        public Line(String sku, int quantity) {
            if (sku == null || sku.isBlank()) {
                throw new IllegalArgumentException("sku is required");
            }
            if (quantity <= 0) {
                throw new IllegalArgumentException("quantity must be greater than 0");
            }
            this.sku = sku;
            this.quantity = quantity;
        }

        public String getSku() {
            return sku;
        }

        public int getQuantity() {
            return quantity;
        }
    }
}
