package com.eventshop.orders.orders_service.application.product;

import com.eventshop.messaging.core.abstractions.EventHandler;
import com.eventshop.orders.orders_service.domain.product.ProductSnapshot;
import com.eventshop.orders.orders_service.domain.product.ProductSnapshotRepository;
import com.eventshop.orders.orders_service.integration.catalog.ProductDetailsUpdated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.CompletableFuture;

@Component
public class ProductDetailsUpdatedHandler implements EventHandler<ProductDetailsUpdated> {

    private static final Logger log = LoggerFactory.getLogger(ProductDetailsUpdatedHandler.class);

    private final ProductSnapshotRepository snapshotRepository;

    public ProductDetailsUpdatedHandler(ProductSnapshotRepository snapshotRepository) {
        this.snapshotRepository = snapshotRepository;
    }

    @Override
    @Transactional
    public CompletableFuture<Void> handleAsync(ProductDetailsUpdated event) {
        log.info("[ProductDetailsUpdatedHandler] Received: productId={}, name={}",
                event.getProductId(), event.getName());

        snapshotRepository.findByProductId(event.getProductId())
                .ifPresentOrElse(
                        snapshot -> {
                            ProductSnapshot updated = snapshot.withDetails(
                                    event.getName(),
                                    event.getCategoryId(),
                                    event.getUpdatedAtUtc()
                            );
                            snapshotRepository.upsert(updated);
                            log.info("[ProductDetailsUpdatedHandler] Snapshot details updated for productId={}", event.getProductId());
                        },
                        () -> log.warn("[ProductDetailsUpdatedHandler] Snapshot NOT found for productId={}", event.getProductId())
                );

        return CompletableFuture.completedFuture(null);
    }
}
