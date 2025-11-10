package com.eventshop.orders.orders_service.infrastructure.persistence.product;

import com.eventshop.orders.orders_service.domain.product.ProductSnapshot;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "product_snapshots")
public class ProductSnapshotEntity {

    @Id
    @Column(name = "product_id", nullable = false, updatable = false)
    private UUID productId;

    @Column(name = "sku", nullable = false, unique = true, length = 200)
    private String sku;

    @Column(name = "name", nullable = false, length = 400)
    private String name;

    @Column(name = "price", nullable = false, precision = 18, scale = 2)
    private BigDecimal price;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "vendor_id")
    private UUID vendorId;

    @Column(name = "category_id")
    private UUID categoryId;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected ProductSnapshotEntity() {
        // JPA
    }

    public ProductSnapshotEntity(UUID productId,
                                 String sku,
                                 String name,
                                 BigDecimal price,
                                 boolean active,
                                 UUID vendorId,
                                 UUID categoryId,
                                 Instant updatedAt) {
        this.productId = productId;
        this.sku = sku;
        this.name = name;
        this.price = price;
        this.active = active;
        this.vendorId = vendorId;
        this.categoryId = categoryId;
        this.updatedAt = updatedAt;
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

    public void setFromDomain(ProductSnapshot snapshot) {
        this.sku = snapshot.getSku();
        this.name = snapshot.getName();
        this.price = snapshot.getPrice();
        this.active = snapshot.isActive();
        this.vendorId = snapshot.getVendorId();
        this.categoryId = snapshot.getCategoryId();
        this.updatedAt = snapshot.getUpdatedAt();
    }

    public ProductSnapshot toDomain() {
        return new ProductSnapshot(
                this.productId,
                this.sku,
                this.name,
                this.price,
                this.active,
                this.vendorId,
                this.categoryId,
                this.updatedAt
        );
    }
}
