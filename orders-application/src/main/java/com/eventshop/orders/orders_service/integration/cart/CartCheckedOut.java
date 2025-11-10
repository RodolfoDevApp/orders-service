package com.eventshop.orders.orders_service.integration.cart;

import com.eventshop.messaging.core.primitives.Event;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CartCheckedOut extends Event {

    private UUID cartId;
    private UUID userId;
    private Instant checkedOutAtUtc;
    private List<Line> lines;

    public CartCheckedOut() {
        super();
    }

    public UUID getCartId() {
        return cartId;
    }

    public void setCartId(UUID cartId) {
        this.cartId = cartId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public Instant getCheckedOutAtUtc() {
        return checkedOutAtUtc;
    }

    public void setCheckedOutAtUtc(Instant checkedOutAtUtc) {
        this.checkedOutAtUtc = checkedOutAtUtc;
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
