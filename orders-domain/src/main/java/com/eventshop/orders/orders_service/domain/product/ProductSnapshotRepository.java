package com.eventshop.orders.orders_service.domain.product;

import java.util.Optional;
import java.util.UUID;

public interface ProductSnapshotRepository {

    Optional<ProductSnapshot> findBySku(String sku);

    Optional<ProductSnapshot> findByProductId(UUID productId);

    void upsert(ProductSnapshot snapshot);
}
