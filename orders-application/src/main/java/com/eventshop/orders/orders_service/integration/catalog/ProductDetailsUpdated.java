package com.eventshop.orders.orders_service.integration.catalog;

import com.eventshop.messaging.core.primitives.Event;

import java.time.Instant;
import java.util.UUID;

public class ProductDetailsUpdated extends Event {

    private UUID productId;
    private String name;
    private String slug;
    private UUID categoryId;
    private Instant updatedAtUtc;

    protected ProductDetailsUpdated() {
        super();
    }

    public UUID getProductId() {
        return productId;
    }

    public void setProductId(UUID productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(UUID categoryId) {
        this.categoryId = categoryId;
    }

    public Instant getUpdatedAtUtc() {
        return updatedAtUtc;
    }

    public void setUpdatedAtUtc(Instant updatedAtUtc) {
        this.updatedAtUtc = updatedAtUtc;
    }
}
