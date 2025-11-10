package com.eventshop.orders.orders_service.application.inventory;

import com.eventshop.messaging.core.abstractions.EventHandler;
import com.eventshop.orders.orders_service.application.outbox.OutboxWriter;
import com.eventshop.orders.orders_service.application.ports.out.OrderRepository;
import com.eventshop.orders.orders_service.domain.order.Order;
import com.eventshop.orders.orders_service.domain.order.events.OrderRejectedEvent;
import com.eventshop.orders.orders_service.integration.inventory.StockReservationFailed;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Component
public class StockReservationFailedHandler implements EventHandler<StockReservationFailed> {

    private static final Logger log = LoggerFactory.getLogger(StockReservationFailedHandler.class);

    private final OrderRepository orderRepository;
    private final OutboxWriter outboxWriter;

    public StockReservationFailedHandler(OrderRepository orderRepository,
                                         OutboxWriter outboxWriter) {
        this.orderRepository = orderRepository;
        this.outboxWriter = outboxWriter;
    }

    @Override
    @Transactional
    public CompletableFuture<Void> handleAsync(StockReservationFailed event) {
        UUID orderId = event.getOrderId();
        if (orderId == null) {
            log.warn("[StockReservationFailedHandler] Received event without orderId");
            return CompletableFuture.completedFuture(null);
        }

        Optional<Order> maybeOrder = orderRepository.findById(orderId);

        if (maybeOrder.isEmpty()) {
            log.warn("[StockReservationFailedHandler] Order not found for orderId={}", orderId);
            return CompletableFuture.completedFuture(null);
        }

        Order order = maybeOrder.get();

        // Mark as REJECTED in domain
        order.reject();
        orderRepository.save(order);

        // Publish rejection for other services (cart, notifications, etc.)
        String reasonCode = "STOCK_REJECTED";
        String reasonDetail = event.getReason();
        outboxWriter.enqueue(OrderRejectedEvent.from(order, reasonCode, reasonDetail));

        log.info("[StockReservationFailedHandler] Order {} marked as REJECTED due to stock failure", orderId);

        return CompletableFuture.completedFuture(null);
    }
}
