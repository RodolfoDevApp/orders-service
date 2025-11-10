package com.eventshop.orders.orders_service.infrastructure.messaging;

import com.eventshop.messaging.core.abstractions.CommandDispatcher;
import com.eventshop.messaging.core.abstractions.EventBus;
import com.eventshop.messaging.rabbitmq.bus.RabbitMqEventBus;
import com.eventshop.messaging.rabbitmq.bus.RabbitMqOptions;
import com.eventshop.orders.orders_service.application.product.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class RabbitMqMessagingConfig {

    // =======================
    // Exchange de Orders
    // =======================

    @Bean
    public RabbitMqOptions ordersRabbitMqOptions(
            @Value("${eventshop.messaging.orders.rabbit.uri}") String uri,
            @Value("${eventshop.messaging.orders.rabbit.exchange}") String exchange,
            @Value("${eventshop.messaging.orders.rabbit.queue-prefix}") String queuePrefix
    ) {
        return RabbitMqOptions.topicDefaults(uri, exchange, queuePrefix);
    }

    /**
     * Bus RabbitMQ para el exchange propio de Orders (orders.events).
     */
    @Bean
    public RabbitMqEventBus ordersRabbitMqEventBus(
            @Qualifier("ordersRabbitMqOptions") RabbitMqOptions ordersRabbitMqOptions
    ) {
        CommandDispatcher dispatcher = null; // commands despues
        return new RabbitMqEventBus(ordersRabbitMqOptions, dispatcher);
    }

    /**
     * EventBus PRINCIPAL del microservicio Orders.
     * Usa explicitamente el bus de Orders.
     */
    @Bean
    @Primary
    public EventBus eventBus(
            @Qualifier("ordersRabbitMqEventBus") RabbitMqEventBus ordersRabbitMqEventBus
    ) {
        return ordersRabbitMqEventBus;
    }

    // =======================
    // Exchange de Catalog
    // =======================

    @Bean
    public RabbitMqOptions catalogRabbitMqOptions(
            @Value("${eventshop.messaging.catalog.rabbit.uri}") String uri,
            @Value("${eventshop.messaging.catalog.rabbit.exchange}") String exchange,
            @Value("${eventshop.messaging.catalog.rabbit.queue-prefix}") String queuePrefix
    ) {
        return RabbitMqOptions.topicDefaults(uri, exchange, queuePrefix);
    }

    /**
     * Bus dedicado al exchange catalog.events.
     * Solo se usa para consumir eventos de Catalog.
     */
    @Bean
    public RabbitMqEventBus catalogRabbitMqEventBus(
            @Qualifier("catalogRabbitMqOptions") RabbitMqOptions catalogRabbitMqOptions
    ) {
        CommandDispatcher dispatcher = null;
        return new RabbitMqEventBus(catalogRabbitMqOptions, dispatcher);
    }

    /**
     * Starter para suscripciones a catalog.events (ProductCreated, etc.).
     */
    @Bean
    public CatalogSubscriptionsStarter catalogSubscriptionsStarter(
            @Qualifier("catalogRabbitMqEventBus") RabbitMqEventBus catalogRabbitMqEventBus,
            ProductCreatedHandler productCreatedHandler,
            ProductPriceChangedHandler productPriceChangedHandler,
            ProductDeactivatedHandler productDeactivatedHandler,
            ProductDiscontinuedHandler productDiscontinuedHandler,
            ProductDetailsUpdatedHandler productDetailsUpdatedHandler
    ) {
        return new CatalogSubscriptionsStarter(
                catalogRabbitMqEventBus,
                productCreatedHandler,
                productPriceChangedHandler,
                productDeactivatedHandler,
                productDiscontinuedHandler,
                productDetailsUpdatedHandler
        );
    }
}
