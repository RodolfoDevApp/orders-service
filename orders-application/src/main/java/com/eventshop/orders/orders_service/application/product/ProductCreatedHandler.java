package com.eventshop.orders.orders_service.application.product;

import com.eventshop.messaging.core.abstractions.EventHandler;
import com.eventshop.orders.orders_service.domain.product.ProductSnapshot;
import com.eventshop.orders.orders_service.domain.product.ProductSnapshotRepository;
import com.eventshop.orders.orders_service.integration.catalog.ProductCreated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.concurrent.CompletableFuture;

@Component
public class ProductCreatedHandler implements EventHandler<ProductCreated> {

    private static final Logger log = LoggerFactory.getLogger(ProductCreatedHandler.class);

    private final ProductSnapshotRepository snapshotRepository;

    public ProductCreatedHandler(ProductSnapshotRepository snapshotRepository) {
        this.snapshotRepository = snapshotRepository;
    }

    @Override
    @Transactional
    public CompletableFuture<Void> handleAsync(ProductCreated event) {
        log.info(
                "[ProductCreatedHandler] Received ProductCreated: productId={}, sku={}, name={}, price={}, active={}, categoryId={}, vendorId={}",
                event.getProductId(),
                event.getSku(),
                event.getName(),
                event.getPrice(),
                event.isActive(),
                event.getCategoryId(),
                event.getVendorId()
        );

        Instant updatedAt = event.getUpdatedAtUtc();
        if (updatedAt == null) {
            updatedAt = Instant.now();
            log.debug("[ProductCreatedHandler] updatedAtUtc is null, using now(): {}", updatedAt);
        }

        ProductSnapshot snapshot = new ProductSnapshot(
                event.getProductId(),
                event.getSku(),
                event.getName(),
                event.getPrice(),
                event.isActive(),
                event.getVendorId(),
                event.getCategoryId(),
                updatedAt
        );

        log.info(
                "[ProductCreatedHandler] Upserting ProductSnapshot: productId={}, sku={}, price={}, active={}",
                snapshot.getProductId(),
                snapshot.getSku(),
                snapshot.getPrice(),
                snapshot.isActive()
        );

        snapshotRepository.upsert(snapshot);

        log.info("[ProductCreatedHandler] ProductSnapshot upserted OK for productId={}, sku={}",
                snapshot.getProductId(), snapshot.getSku());

        return CompletableFuture.completedFuture(null);
    }
}
