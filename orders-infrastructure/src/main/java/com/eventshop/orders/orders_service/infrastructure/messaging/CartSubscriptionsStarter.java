package com.eventshop.orders.orders_service.infrastructure.messaging;

import com.eventshop.messaging.rabbitmq.bus.RabbitMqEventBus;
import com.eventshop.orders.orders_service.application.cart.CartCheckedOutHandler;
import com.eventshop.orders.orders_service.integration.cart.CartCheckedOut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.SmartLifecycle;

public class CartSubscriptionsStarter implements SmartLifecycle {

    private static final Logger log = LoggerFactory.getLogger(CartSubscriptionsStarter.class);

    private final RabbitMqEventBus cartRabbitMqEventBus;
    private final CartCheckedOutHandler cartCheckedOutHandler;

    private boolean running = false;

    public CartSubscriptionsStarter(
            RabbitMqEventBus cartRabbitMqEventBus,
            CartCheckedOutHandler cartCheckedOutHandler
    ) {
        this.cartRabbitMqEventBus = cartRabbitMqEventBus;
        this.cartCheckedOutHandler = cartCheckedOutHandler;
    }

    @Override
    public void start() {
        try {
            cartRabbitMqEventBus.subscribe(CartCheckedOut.class, cartCheckedOutHandler);

            cartRabbitMqEventBus.startConsumers();
            running = true;
            log.info("CartSubscriptionsStarter started (cart.events).");
        } catch (Exception ex) {
            throw new RuntimeException("Error starting Cart subscriptions", ex);
        }
    }

    @Override
    public void stop() {
        try {
            cartRabbitMqEventBus.stop();
        } catch (Exception ignored) {
        } finally {
            running = false;
            log.info("CartSubscriptionsStarter stopped.");
        }
    }

    @Override
    public boolean isRunning() {
        return running;
    }
}
