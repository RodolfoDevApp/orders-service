package com.eventshop.orders.orders_service.application.product;

import com.eventshop.messaging.core.abstractions.EventHandler;
import com.eventshop.orders.orders_service.domain.product.ProductSnapshot;
import com.eventshop.orders.orders_service.domain.product.ProductSnapshotRepository;
import com.eventshop.orders.orders_service.integration.catalog.ProductDiscontinued;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.CompletableFuture;

@Component
public class ProductDiscontinuedHandler implements EventHandler<ProductDiscontinued> {

    private static final Logger log = LoggerFactory.getLogger(ProductDiscontinuedHandler.class);

    private final ProductSnapshotRepository snapshotRepository;

    public ProductDiscontinuedHandler(ProductSnapshotRepository snapshotRepository) {
        this.snapshotRepository = snapshotRepository;
    }

    @Override
    @Transactional
    public CompletableFuture<Void> handleAsync(ProductDiscontinued event) {
        log.info("[ProductDiscontinuedHandler] Received: productId={}", event.getProductId());

        snapshotRepository.findByProductId(event.getProductId())
                .ifPresentOrElse(
                        snapshot -> {
                            ProductSnapshot updated = snapshot.withActive(false, event.getUpdatedAtUtc());
                            snapshotRepository.upsert(updated);
                            log.info("[ProductDiscontinuedHandler] Snapshot marked discontinued/disabled for productId={}", event.getProductId());
                        },
                        () -> log.warn("[ProductDiscontinuedHandler] Snapshot NOT found for productId={}", event.getProductId())
                );

        return CompletableFuture.completedFuture(null);
    }
}
