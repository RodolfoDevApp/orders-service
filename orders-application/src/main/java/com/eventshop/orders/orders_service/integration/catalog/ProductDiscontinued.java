package com.eventshop.orders.orders_service.integration.catalog;

import com.eventshop.messaging.core.primitives.Event;

import java.time.Instant;
import java.util.UUID;

public class ProductDiscontinued extends Event {

    private UUID productId;
    private Instant updatedAtUtc;

    protected ProductDiscontinued() {
        super();
    }

    public UUID getProductId() {
        return productId;
    }

    public void setProductId(UUID productId) {
        this.productId = productId;
    }

    public Instant getUpdatedAtUtc() {
        return updatedAtUtc;
    }

    public void setUpdatedAtUtc(Instant updatedAtUtc) {
        this.updatedAtUtc = updatedAtUtc;
    }
}
