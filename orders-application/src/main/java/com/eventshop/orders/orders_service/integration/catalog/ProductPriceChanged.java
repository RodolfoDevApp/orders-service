package com.eventshop.orders.orders_service.integration.catalog;

import com.eventshop.messaging.core.primitives.Event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class ProductPriceChanged extends Event {

    private UUID productId;
    private BigDecimal price;
    private Instant updatedAtUtc;

    protected ProductPriceChanged() {
        super();
    }

    public UUID getProductId() {
        return productId;
    }

    public void setProductId(UUID productId) {
        this.productId = productId;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Instant getUpdatedAtUtc() {
        return updatedAtUtc;
    }

    public void setUpdatedAtUtc(Instant updatedAtUtc) {
        this.updatedAtUtc = updatedAtUtc;
    }
}
