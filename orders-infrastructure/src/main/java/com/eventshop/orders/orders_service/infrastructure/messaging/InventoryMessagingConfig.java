package com.eventshop.orders.orders_service.infrastructure.messaging;

import com.eventshop.messaging.core.abstractions.CommandDispatcher;
import com.eventshop.messaging.rabbitmq.bus.RabbitMqEventBus;
import com.eventshop.messaging.rabbitmq.bus.RabbitMqOptions;
import com.eventshop.orders.orders_service.application.inventory.StockReservedHandler;
import com.eventshop.orders.orders_service.application.inventory.StockReservationFailedHandler;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InventoryMessagingConfig {

    // =======================
    // Exchange de Inventory
    // =======================

    @Bean
    public RabbitMqOptions inventoryRabbitMqOptions(
            @Value("${eventshop.messaging.inventory.rabbit.uri}") String uri,
            @Value("${eventshop.messaging.inventory.rabbit.exchange}") String exchange,
            @Value("${eventshop.messaging.inventory.rabbit.queue-prefix}") String queuePrefix
    ) {
        return RabbitMqOptions.topicDefaults(uri, exchange, queuePrefix);
    }

    /**
     * Bus dedicado al exchange inventory.events (solo consumo).
     */
    @Bean
    public RabbitMqEventBus inventoryRabbitMqEventBus(
            @Qualifier("inventoryRabbitMqOptions") RabbitMqOptions inventoryRabbitMqOptions
    ) {
        CommandDispatcher dispatcher = null;
        return new RabbitMqEventBus(inventoryRabbitMqOptions, dispatcher);
    }

    /**
     * Starter para suscripciones a inventory.events.
     */
    @Bean
    public InventorySubscriptionsStarter inventorySubscriptionsStarter(
            @Qualifier("inventoryRabbitMqEventBus") RabbitMqEventBus inventoryRabbitMqEventBus,
            StockReservedHandler stockReservedHandler,
            StockReservationFailedHandler stockReservationFailedHandler
    ) {
        return new InventorySubscriptionsStarter(
                inventoryRabbitMqEventBus,
                stockReservedHandler,
                stockReservationFailedHandler
        );
    }
}
