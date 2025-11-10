package com.eventshop.orders.orders_service.application.product;

import com.eventshop.messaging.core.abstractions.EventHandler;
import com.eventshop.orders.orders_service.domain.product.ProductSnapshot;
import com.eventshop.orders.orders_service.domain.product.ProductSnapshotRepository;
import com.eventshop.orders.orders_service.integration.catalog.ProductPriceChanged;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.CompletableFuture;

@Component
public class ProductPriceChangedHandler implements EventHandler<ProductPriceChanged> {

    private static final Logger log = LoggerFactory.getLogger(ProductPriceChangedHandler.class);

    private final ProductSnapshotRepository snapshotRepository;

    public ProductPriceChangedHandler(ProductSnapshotRepository snapshotRepository) {
        this.snapshotRepository = snapshotRepository;
    }

    @Override
    @Transactional
    public CompletableFuture<Void> handleAsync(ProductPriceChanged event) {
        log.info("[ProductPriceChangedHandler] Received: productId={}, price={}",
                event.getProductId(), event.getPrice());

        snapshotRepository.findByProductId(event.getProductId())
                .ifPresentOrElse(
                        snapshot -> {
                            ProductSnapshot updated = snapshot.withPrice(
                                    event.getPrice(),
                                    event.getUpdatedAtUtc()
                            );
                            snapshotRepository.upsert(updated);
                            log.info("[ProductPriceChangedHandler] Snapshot updated for productId={}", event.getProductId());
                        },
                        () -> log.warn("[ProductPriceChangedHandler] Snapshot NOT found for productId={}", event.getProductId())
                );

        return CompletableFuture.completedFuture(null);
    }
}
