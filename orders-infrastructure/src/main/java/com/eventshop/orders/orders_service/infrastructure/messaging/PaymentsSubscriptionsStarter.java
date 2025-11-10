package com.eventshop.orders.orders_service.infrastructure.messaging;

import com.eventshop.messaging.rabbitmq.bus.RabbitMqEventBus;
import com.eventshop.orders.orders_service.application.payments.PaymentSucceededHandler;
import com.eventshop.orders.orders_service.application.payments.PaymentFailedHandler;
import com.eventshop.orders.orders_service.integration.payments.PaymentSucceeded;
import com.eventshop.orders.orders_service.integration.payments.PaymentFailed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.SmartLifecycle;

public class PaymentsSubscriptionsStarter implements SmartLifecycle {

    private static final Logger log = LoggerFactory.getLogger(PaymentsSubscriptionsStarter.class);

    private final RabbitMqEventBus paymentsRabbitMqEventBus;
    private final PaymentSucceededHandler paymentSucceededHandler;
    private final PaymentFailedHandler paymentFailedHandler;

    private boolean running = false;

    public PaymentsSubscriptionsStarter(
            RabbitMqEventBus paymentsRabbitMqEventBus,
            PaymentSucceededHandler paymentSucceededHandler,
            PaymentFailedHandler paymentFailedHandler
    ) {
        this.paymentsRabbitMqEventBus = paymentsRabbitMqEventBus;
        this.paymentSucceededHandler = paymentSucceededHandler;
        this.paymentFailedHandler = paymentFailedHandler;
    }

    @Override
    public void start() {
        try {
            paymentsRabbitMqEventBus.subscribe(PaymentSucceeded.class, paymentSucceededHandler);
            paymentsRabbitMqEventBus.subscribe(PaymentFailed.class,    paymentFailedHandler);

            paymentsRabbitMqEventBus.startConsumers();
            running = true;
            log.info("PaymentsSubscriptionsStarter started (payments.events).");
        } catch (Exception ex) {
            throw new RuntimeException("Error starting Payments subscriptions", ex);
        }
    }

    @Override
    public void stop() {
        try {
            paymentsRabbitMqEventBus.stop();
        } catch (Exception ignored) {
        } finally {
            running = false;
            log.info("PaymentsSubscriptionsStarter stopped.");
        }
    }

    @Override
    public boolean isRunning() {
        return running;
    }
}
