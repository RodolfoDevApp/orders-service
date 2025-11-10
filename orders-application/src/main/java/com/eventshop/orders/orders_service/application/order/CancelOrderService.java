package com.eventshop.orders.orders_service.application.order;

import com.eventshop.orders.orders_service.application.outbox.OutboxWriter;
import com.eventshop.orders.orders_service.application.ports.out.OrderRepository;
import com.eventshop.orders.orders_service.domain.order.Order;
import com.eventshop.orders.orders_service.domain.order.events.OrderCancelledEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class CancelOrderService {

    private final OrderRepository orderRepository;
    private final OutboxWriter outboxWriter;

    public CancelOrderService(OrderRepository orderRepository,
                              OutboxWriter outboxWriter) {
        this.orderRepository = orderRepository;
        this.outboxWriter = outboxWriter;
    }

    @Transactional
    public Optional<Order> handle(CancelOrderCommand command) {
        UUID orderId = command.getOrderId();

        return orderRepository
                .findById(orderId)
                .map(order -> {
                    // cambiar estado en el agregado
                    order.cancel();

                    // persistir
                    orderRepository.save(order);

                    // publicar evento de integracion
                    OrderCancelledEvent event = OrderCancelledEvent.from(order);
                    outboxWriter.enqueue(event);

                    return order;
                });
    }
}
