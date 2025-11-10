package com.eventshop.orders.orders_service.infrastructure.persistence.product;

import com.eventshop.orders.orders_service.domain.product.ProductSnapshot;
import com.eventshop.orders.orders_service.domain.product.ProductSnapshotRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaProductSnapshotRepositoryAdapter implements ProductSnapshotRepository {

    private final JpaProductSnapshotJpaRepository jpaRepository;

    public JpaProductSnapshotRepositoryAdapter(JpaProductSnapshotJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<ProductSnapshot> findBySku(String sku) {
        return jpaRepository.findBySku(sku)
                .map(ProductSnapshotEntity::toDomain);
    }

    @Override
    public Optional<ProductSnapshot> findByProductId(UUID productId) {
        return jpaRepository.findByProductId(productId)
                .map(ProductSnapshotEntity::toDomain);
    }

    @Override
    public void upsert(ProductSnapshot snapshot) {
        ProductSnapshotEntity entity = jpaRepository
                .findByProductId(snapshot.getProductId())
                .orElseGet(() -> new ProductSnapshotEntity(
                        snapshot.getProductId(),
                        snapshot.getSku(),
                        snapshot.getName(),
                        snapshot.getPrice(),
                        snapshot.isActive(),
                        snapshot.getVendorId(),
                        snapshot.getCategoryId(),
                        snapshot.getUpdatedAt()
                ));

        entity.setFromDomain(snapshot);
        jpaRepository.save(entity);
    }
}
