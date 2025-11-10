package com.eventshop.orders.orders_service.infrastructure.messaging;

import com.eventshop.messaging.rabbitmq.bus.RabbitMqEventBus;
import com.eventshop.orders.orders_service.application.product.ProductCreatedHandler;
import com.eventshop.orders.orders_service.application.product.ProductPriceChangedHandler;
import com.eventshop.orders.orders_service.application.product.ProductDeactivatedHandler;
import com.eventshop.orders.orders_service.application.product.ProductDiscontinuedHandler;
import com.eventshop.orders.orders_service.application.product.ProductDetailsUpdatedHandler;
import com.eventshop.orders.orders_service.integration.catalog.ProductCreated;
import com.eventshop.orders.orders_service.integration.catalog.ProductPriceChanged;
import com.eventshop.orders.orders_service.integration.catalog.ProductDeactivated;
import com.eventshop.orders.orders_service.integration.catalog.ProductDiscontinued;
import com.eventshop.orders.orders_service.integration.catalog.ProductDetailsUpdated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.SmartLifecycle;

/**
 * Starter especifico para el exchange catalog.events.
 * Registra los handlers de Catalog en el RabbitMqEventBus correspondiente
 * y arranca los consumidores.
 */
public class CatalogSubscriptionsStarter implements SmartLifecycle {

    private static final Logger log = LoggerFactory.getLogger(CatalogSubscriptionsStarter.class);

    private final RabbitMqEventBus catalogRabbitMqEventBus;
    private final ProductCreatedHandler productCreatedHandler;
    private final ProductPriceChangedHandler productPriceChangedHandler;
    private final ProductDeactivatedHandler productDeactivatedHandler;
    private final ProductDiscontinuedHandler productDiscontinuedHandler;
    private final ProductDetailsUpdatedHandler productDetailsUpdatedHandler;

    private boolean running = false;

    public CatalogSubscriptionsStarter(
            RabbitMqEventBus catalogRabbitMqEventBus,
            ProductCreatedHandler productCreatedHandler,
            ProductPriceChangedHandler productPriceChangedHandler,
            ProductDeactivatedHandler productDeactivatedHandler,
            ProductDiscontinuedHandler productDiscontinuedHandler,
            ProductDetailsUpdatedHandler productDetailsUpdatedHandler) {

        this.catalogRabbitMqEventBus = catalogRabbitMqEventBus;
        this.productCreatedHandler = productCreatedHandler;
        this.productPriceChangedHandler = productPriceChangedHandler;
        this.productDeactivatedHandler = productDeactivatedHandler;
        this.productDiscontinuedHandler = productDiscontinuedHandler;
        this.productDetailsUpdatedHandler = productDetailsUpdatedHandler;
    }

    @Override
    public void start() {
        try {
            catalogRabbitMqEventBus.subscribe(ProductCreated.class,        productCreatedHandler);
            catalogRabbitMqEventBus.subscribe(ProductPriceChanged.class,   productPriceChangedHandler);
            catalogRabbitMqEventBus.subscribe(ProductDeactivated.class,    productDeactivatedHandler);
            catalogRabbitMqEventBus.subscribe(ProductDiscontinued.class,   productDiscontinuedHandler);
            catalogRabbitMqEventBus.subscribe(ProductDetailsUpdated.class, productDetailsUpdatedHandler);

            catalogRabbitMqEventBus.startConsumers();
            running = true;
            log.info("CatalogSubscriptionsStarter started (catalog.events).");
        } catch (Exception ex) {
            throw new RuntimeException("Error starting Catalog subscriptions", ex);
        }
    }

    @Override
    public void stop() {
        try {
            catalogRabbitMqEventBus.stop();
        } catch (Exception ignored) {
        } finally {
            running = false;
            log.info("CatalogSubscriptionsStarter stopped.");
        }
    }

    @Override
    public boolean isRunning() {
        return running;
    }
}
