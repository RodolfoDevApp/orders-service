package com.eventshop.orders.orders_service.infrastructure.messaging;

import com.eventshop.messaging.core.abstractions.CommandDispatcher;
import com.eventshop.messaging.rabbitmq.bus.RabbitMqEventBus;
import com.eventshop.messaging.rabbitmq.bus.RabbitMqOptions;
import com.eventshop.orders.orders_service.application.cart.CartCheckedOutHandler;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CartMessagingConfig {

    // =======================
    // Exchange de Cart
    // =======================

    @Bean
    public RabbitMqOptions cartRabbitMqOptions(
            @Value("${eventshop.messaging.cart.rabbit.uri}") String uri,
            @Value("${eventshop.messaging.cart.rabbit.exchange}") String exchange,
            @Value("${eventshop.messaging.cart.rabbit.queue-prefix}") String queuePrefix
    ) {
        return RabbitMqOptions.topicDefaults(uri, exchange, queuePrefix);
    }

    /**
     * Bus dedicado al exchange cart.events (solo consumo).
     */
    @Bean
    public RabbitMqEventBus cartRabbitMqEventBus(
            @Qualifier("cartRabbitMqOptions") RabbitMqOptions cartRabbitMqOptions
    ) {
        CommandDispatcher dispatcher = null;
        return new RabbitMqEventBus(cartRabbitMqOptions, dispatcher);
    }

    /**
     * Starter para suscripciones a cart.events.
     */
    @Bean
    public CartSubscriptionsStarter cartSubscriptionsStarter(
            @Qualifier("cartRabbitMqEventBus") RabbitMqEventBus cartRabbitMqEventBus,
            CartCheckedOutHandler cartCheckedOutHandler
    ) {
        return new CartSubscriptionsStarter(
                cartRabbitMqEventBus,
                cartCheckedOutHandler
        );
    }
}
