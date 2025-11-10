package com.eventshop.orders.orders_service.infrastructure.messaging;

import com.eventshop.messaging.rabbitmq.bus.RabbitMqEventBus;
import com.eventshop.orders.orders_service.application.inventory.StockReservedHandler;
import com.eventshop.orders.orders_service.application.inventory.StockReservationFailedHandler;
import com.eventshop.orders.orders_service.integration.inventory.StockReserved;
import com.eventshop.orders.orders_service.integration.inventory.StockReservationFailed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.SmartLifecycle;

public class InventorySubscriptionsStarter implements SmartLifecycle {

    private static final Logger log = LoggerFactory.getLogger(InventorySubscriptionsStarter.class);

    private final RabbitMqEventBus inventoryRabbitMqEventBus;
    private final StockReservedHandler stockReservedHandler;
    private final StockReservationFailedHandler stockReservationFailedHandler;

    private boolean running = false;

    public InventorySubscriptionsStarter(
            RabbitMqEventBus inventoryRabbitMqEventBus,
            StockReservedHandler stockReservedHandler,
            StockReservationFailedHandler stockReservationFailedHandler
    ) {
        this.inventoryRabbitMqEventBus = inventoryRabbitMqEventBus;
        this.stockReservedHandler = stockReservedHandler;
        this.stockReservationFailedHandler = stockReservationFailedHandler;
    }

    @Override
    public void start() {
        try {
            inventoryRabbitMqEventBus.subscribe(StockReserved.class,         stockReservedHandler);
            inventoryRabbitMqEventBus.subscribe(StockReservationFailed.class, stockReservationFailedHandler);

            inventoryRabbitMqEventBus.startConsumers();
            running = true;
            log.info("InventorySubscriptionsStarter started (inventory.events).");
        } catch (Exception ex) {
            throw new RuntimeException("Error starting Inventory subscriptions", ex);
        }
    }

    @Override
    public void stop() {
        try {
            inventoryRabbitMqEventBus.stop();
        } catch (Exception ignored) {
        } finally {
            running = false;
            log.info("InventorySubscriptionsStarter stopped.");
        }
    }

    @Override
    public boolean isRunning() {
        return running;
    }
}
