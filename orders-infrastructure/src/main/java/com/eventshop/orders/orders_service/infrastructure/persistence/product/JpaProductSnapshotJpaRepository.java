package com.eventshop.orders.orders_service.infrastructure.persistence.product;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JpaProductSnapshotJpaRepository extends JpaRepository<ProductSnapshotEntity, UUID> {

    Optional<ProductSnapshotEntity> findBySku(String sku);

    Optional<ProductSnapshotEntity> findByProductId(UUID productId);
}
