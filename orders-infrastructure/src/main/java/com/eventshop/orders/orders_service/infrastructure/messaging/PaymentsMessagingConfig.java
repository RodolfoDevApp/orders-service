package com.eventshop.orders.orders_service.infrastructure.messaging;

import com.eventshop.messaging.core.abstractions.CommandDispatcher;
import com.eventshop.messaging.rabbitmq.bus.RabbitMqEventBus;
import com.eventshop.messaging.rabbitmq.bus.RabbitMqOptions;
import com.eventshop.orders.orders_service.application.payments.PaymentSucceededHandler;
import com.eventshop.orders.orders_service.application.payments.PaymentFailedHandler;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PaymentsMessagingConfig {

    // =======================
    // Exchange de Payments
    // =======================

    @Bean
    public RabbitMqOptions paymentsRabbitMqOptions(
            @Value("${eventshop.messaging.payments.rabbit.uri}") String uri,
            @Value("${eventshop.messaging.payments.rabbit.exchange}") String exchange,
            @Value("${eventshop.messaging.payments.rabbit.queue-prefix}") String queuePrefix
    ) {
        return RabbitMqOptions.topicDefaults(uri, exchange, queuePrefix);
    }

    /**
     * Bus dedicado al exchange payments.events (solo consumo).
     */
    @Bean
    public RabbitMqEventBus paymentsRabbitMqEventBus(
            @Qualifier("paymentsRabbitMqOptions") RabbitMqOptions paymentsRabbitMqOptions
    ) {
        CommandDispatcher dispatcher = null;
        return new RabbitMqEventBus(paymentsRabbitMqOptions, dispatcher);
    }

    /**
     * Starter para suscripciones a payments.events.
     */
    @Bean
    public PaymentsSubscriptionsStarter paymentsSubscriptionsStarter(
            @Qualifier("paymentsRabbitMqEventBus") RabbitMqEventBus paymentsRabbitMqEventBus,
            PaymentSucceededHandler paymentSucceededHandler,
            PaymentFailedHandler paymentFailedHandler
    ) {
        return new PaymentsSubscriptionsStarter(
                paymentsRabbitMqEventBus,
                paymentSucceededHandler,
                paymentFailedHandler
        );
    }
}
