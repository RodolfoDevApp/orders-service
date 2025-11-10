package com.eventshop.orders.orders_service.application.order;

import com.eventshop.orders.orders_service.application.outbox.OutboxWriter;
import com.eventshop.orders.orders_service.application.ports.out.OrderRepository;
import com.eventshop.orders.orders_service.domain.order.Order;
import com.eventshop.orders.orders_service.domain.order.OrderLine;
import com.eventshop.orders.orders_service.domain.order.events.OrderPlacedEvent;
import com.eventshop.orders.orders_service.domain.product.ProductSnapshot;
import com.eventshop.orders.orders_service.domain.product.ProductSnapshotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Caso de uso para colocar una nueva orden (multi-line).
 * - Lee el snapshot de cada producto por SKU.
 * - Construye la orden de dominio con todas las lineas.
 * - Persiste la orden.
 * - Encola un OrderPlacedEvent en la outbox para publicarlo via RabbitMQ.
 */
@Service
public class PlaceOrderService {

    private final ProductSnapshotRepository productSnapshotRepository;
    private final OrderRepository orderRepository;
    private final OutboxWriter outboxWriter;

    public PlaceOrderService(ProductSnapshotRepository productSnapshotRepository,
                             OrderRepository orderRepository,
                             OutboxWriter outboxWriter) {
        this.productSnapshotRepository = productSnapshotRepository;
        this.orderRepository = orderRepository;
        this.outboxWriter = outboxWriter;
    }

    @Transactional
    public UUID handle(PlaceOrderCommand command) {

        // Construimos todas las OrderLine a partir de las lineas del comando
        List<OrderLine> lines = command.getLines()
                .stream()
                .map(cmdLine -> {
                    // Cargar snapshot del producto
                    ProductSnapshot snapshot = productSnapshotRepository
                            .findBySku(cmdLine.getSku())
                            .orElseThrow(() -> new IllegalArgumentException(
                                    "Product snapshot not found for sku: " + cmdLine.getSku()
                            ));

                    if (!snapshot.isActive()) {
                        throw new IllegalStateException("Product is not active: " + cmdLine.getSku());
                    }

                    // Cada linea usa precio del snapshot (no del request)
                    return new OrderLine(
                            snapshot.getSku(),
                            cmdLine.getQuantity(),
                            snapshot.getPrice()
                    );
                })
                .collect(Collectors.toList());

        Order order = Order.placeNewOrder(command.getUserId(), lines);

        // Persistir la orden
        orderRepository.save(order);

        // Encolar evento de integracion para Inventory
        OrderPlacedEvent event = OrderPlacedEvent.from(order);
        outboxWriter.enqueue(event);

        return order.getId();
    }
}
