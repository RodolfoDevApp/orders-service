package com.eventshop.orders.orders_service.integration.inventory;

import com.eventshop.messaging.core.primitives.Event;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public class StockReserved extends Event {

    private UUID orderId;
    private UUID userId;
    private Instant reservedAtUtc;
    private List<Line> lines;

    public StockReserved() {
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

    public Instant getReservedAtUtc() {
        return reservedAtUtc;
    }

    public void setReservedAtUtc(Instant reservedAtUtc) {
        this.reservedAtUtc = reservedAtUtc;
    }

    public List<Line> getLines() {
        return lines;
    }

    public void setLines(List<Line> lines) {
        this.lines = lines;
    }

    public static class Line {

        private String sku;
        private int quantity;

        public Line() {
        }

        public Line(String sku, int quantity) {
            this.sku = sku;
            this.quantity = quantity;
        }

        public String getSku() {
            return sku;
        }

        public void setSku(String sku) {
            this.sku = sku;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }
    }
}
