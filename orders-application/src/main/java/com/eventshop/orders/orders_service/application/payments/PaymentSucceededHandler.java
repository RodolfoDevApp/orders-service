package com.eventshop.orders.orders_service.application.payments;

import com.eventshop.messaging.core.abstractions.EventHandler;
import com.eventshop.orders.orders_service.application.outbox.OutboxWriter;
import com.eventshop.orders.orders_service.application.ports.out.OrderRepository;
import com.eventshop.orders.orders_service.domain.order.Order;
import com.eventshop.orders.orders_service.domain.order.events.OrderPaidEvent;
import com.eventshop.orders.orders_service.integration.payments.PaymentSucceeded;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Component
public class PaymentSucceededHandler implements EventHandler<PaymentSucceeded> {

    private static final Logger log = LoggerFactory.getLogger(PaymentSucceededHandler.class);

    private final OrderRepository orderRepository;
    private final OutboxWriter outboxWriter;

    public PaymentSucceededHandler(OrderRepository orderRepository,
                                   OutboxWriter outboxWriter) {
        this.orderRepository = orderRepository;
        this.outboxWriter = outboxWriter;
    }

    @Override
    @Transactional
    public CompletableFuture<Void> handleAsync(PaymentSucceeded event) {
        UUID orderId = event.getOrderId();
        if (orderId == null) {
            log.warn("[PaymentSucceededHandler] Received event without orderId");
            return CompletableFuture.completedFuture(null);
        }

        Optional<Order> maybeOrder = orderRepository.findById(orderId);

        if (maybeOrder.isEmpty()) {
            log.warn("[PaymentSucceededHandler] Order not found for orderId={}", orderId);
            return CompletableFuture.completedFuture(null);
        }

        Order order = maybeOrder.get();

        // Cambiar estado a PAID
        order.markPaid();
        orderRepository.save(order);

        // Publicar evento de integracion para otros servicios
        OrderPaidEvent integrationEvent = OrderPaidEvent.from(
                order,
                event.getPaymentId(),
                event.getProvider(),
                event.getPaidAtUtc()
        );
        outboxWriter.enqueue(integrationEvent);

        log.info("[PaymentSucceededHandler] Order {} marked as PAID", orderId);

        return CompletableFuture.completedFuture(null);
    }
}
