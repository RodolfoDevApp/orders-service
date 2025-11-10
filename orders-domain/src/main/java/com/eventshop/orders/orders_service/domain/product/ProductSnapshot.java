package com.eventshop.orders.orders_service.domain.product;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class ProductSnapshot {

    private final UUID productId;
    private final String sku;
    private final String name;
    private final BigDecimal price;
    private final boolean active;
    private final UUID vendorId;
    private final UUID categoryId;
    private final Instant updatedAt;

    public ProductSnapshot(UUID productId,
                           String sku,
                           String name,
                           BigDecimal price,
                           boolean active,
                           UUID vendorId,
                           UUID categoryId,
                           Instant updatedAt) {

        this.productId = Objects.requireNonNull(productId, "productId is required");
        this.sku = Objects.requireNonNull(sku, "sku is required");
        this.name = Objects.requireNonNull(name, "name is required");
        this.price = Objects.requireNonNull(price, "price is required");
        this.active = active;
        this.vendorId = vendorId;
        this.categoryId = categoryId;
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt is required");
    }

    public UUID getProductId() {
        return productId;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public boolean isActive() {
        return active;
    }

    public UUID getVendorId() {
        return vendorId;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public ProductSnapshot withPrice(BigDecimal newPrice, Instant updatedAt) {
        return new ProductSnapshot(
                productId,
                sku,
                name,
                newPrice,
                active,
                vendorId,
                categoryId,
                updatedAt
        );
    }

    public ProductSnapshot withDetails(String newName,
                                       UUID newCategoryId,
                                       Instant updatedAt) {
        return new ProductSnapshot(
                productId,
                sku,
                newName,
                price,
                active,
                vendorId,
                newCategoryId,
                updatedAt
        );
    }

    public ProductSnapshot withActive(boolean newActive, Instant updatedAt) {
        return new ProductSnapshot(
                productId,
                sku,
                name,
                price,
                newActive,
                vendorId,
                categoryId,
                updatedAt
        );
    }
}
