package com.eventshop.orders.orders_service.application.payments;

import com.eventshop.messaging.core.abstractions.EventHandler;
import com.eventshop.orders.orders_service.application.outbox.OutboxWriter;
import com.eventshop.orders.orders_service.application.ports.out.OrderRepository;
import com.eventshop.orders.orders_service.domain.order.Order;
import com.eventshop.orders.orders_service.domain.order.events.OrderRejectedEvent;
import com.eventshop.orders.orders_service.integration.payments.PaymentFailed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Component
public class PaymentFailedHandler implements EventHandler<PaymentFailed> {

    private static final Logger log = LoggerFactory.getLogger(PaymentFailedHandler.class);

    private final OrderRepository orderRepository;
    private final OutboxWriter outboxWriter;

    public PaymentFailedHandler(OrderRepository orderRepository,
                                OutboxWriter outboxWriter) {
        this.orderRepository = orderRepository;
        this.outboxWriter = outboxWriter;
    }

    @Override
    @Transactional
    public CompletableFuture<Void> handleAsync(PaymentFailed event) {
        UUID orderId = event.getOrderId();
        if (orderId == null) {
            log.warn("[PaymentFailedHandler] Received event without orderId");
            return CompletableFuture.completedFuture(null);
        }

        Optional<Order> maybeOrder = orderRepository.findById(orderId);

        if (maybeOrder.isEmpty()) {
            log.warn("[PaymentFailedHandler] Order not found for orderId={}", orderId);
            return CompletableFuture.completedFuture(null);
        }

        Order order = maybeOrder.get();

        // Mark as rejected (payment failure)
        order.reject();
        orderRepository.save(order);

        String reasonCode = "PAYMENT_FAILED";
        String reasonDetail = event.getFailureReason();
        outboxWriter.enqueue(OrderRejectedEvent.from(order, reasonCode, reasonDetail));

        log.info("[PaymentFailedHandler] Order {} marked as REJECTED due to payment failure", orderId);

        return CompletableFuture.completedFuture(null);
    }
}
