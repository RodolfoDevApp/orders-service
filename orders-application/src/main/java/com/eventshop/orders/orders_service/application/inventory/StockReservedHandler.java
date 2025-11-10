package com.eventshop.orders.orders_service.application.inventory;

import com.eventshop.messaging.core.abstractions.EventHandler;
import com.eventshop.orders.orders_service.application.outbox.OutboxWriter;
import com.eventshop.orders.orders_service.application.ports.out.OrderRepository;
import com.eventshop.orders.orders_service.domain.order.Order;
import com.eventshop.orders.orders_service.domain.order.events.OrderPaymentRequestedEvent;
import com.eventshop.orders.orders_service.integration.inventory.StockReserved;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Component
public class StockReservedHandler implements EventHandler<StockReserved> {

    private static final Logger log = LoggerFactory.getLogger(StockReservedHandler.class);

    private final OrderRepository orderRepository;
    private final OutboxWriter outboxWriter;

    public StockReservedHandler(OrderRepository orderRepository,
                                OutboxWriter outboxWriter) {
        this.orderRepository = orderRepository;
        this.outboxWriter = outboxWriter;
    }

    @Override
    @Transactional
    public CompletableFuture<Void> handleAsync(StockReserved event) {
        UUID orderId = event.getOrderId();
        if (orderId == null) {
            log.warn("[StockReservedHandler] Received event without orderId");
            return CompletableFuture.completedFuture(null);
        }

        Optional<Order> maybeOrder = orderRepository.findById(orderId);

        if (maybeOrder.isEmpty()) {
            log.warn("[StockReservedHandler] Order not found for orderId={}", orderId);
            return CompletableFuture.completedFuture(null);
        }

        Order order = maybeOrder.get();

        // Move to WAITING_PAYMENT
        order.markWaitingPayment();
        orderRepository.save(order);

        // Ask Payments to charge this order
        outboxWriter.enqueue(OrderPaymentRequestedEvent.from(order));

        log.info("[StockReservedHandler] Order {} moved to WAITING_PAYMENT and payment requested", orderId);

        return CompletableFuture.completedFuture(null);
    }
}
