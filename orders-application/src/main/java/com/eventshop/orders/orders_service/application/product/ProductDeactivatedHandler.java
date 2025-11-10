package com.eventshop.orders.orders_service.application.product;

import com.eventshop.messaging.core.abstractions.EventHandler;
import com.eventshop.orders.orders_service.domain.product.ProductSnapshot;
import com.eventshop.orders.orders_service.domain.product.ProductSnapshotRepository;
import com.eventshop.orders.orders_service.integration.catalog.ProductDeactivated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.CompletableFuture;

@Component
public class ProductDeactivatedHandler implements EventHandler<ProductDeactivated> {

    private static final Logger log = LoggerFactory.getLogger(ProductDeactivatedHandler.class);

    private final ProductSnapshotRepository snapshotRepository;

    public ProductDeactivatedHandler(ProductSnapshotRepository snapshotRepository) {
        this.snapshotRepository = snapshotRepository;
    }

    @Override
    @Transactional
    public CompletableFuture<Void> handleAsync(ProductDeactivated event) {
        log.info("[ProductDeactivatedHandler] Received: productId={}", event.getProductId());

        snapshotRepository.findByProductId(event.getProductId())
                .ifPresentOrElse(
                        snapshot -> {
                            ProductSnapshot updated = snapshot.withActive(false, event.getUpdatedAtUtc());
                            snapshotRepository.upsert(updated);
                            log.info("[ProductDeactivatedHandler] Snapshot deactivated for productId={}", event.getProductId());
                        },
                        () -> log.warn("[ProductDeactivatedHandler] Snapshot NOT found for productId={}", event.getProductId())
                );

        return CompletableFuture.completedFuture(null);
    }
}
