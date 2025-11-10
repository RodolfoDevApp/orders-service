package com.eventshop.orders.orders_service.domain.order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Order {

    private final UUID id;
    private final UUID userId;
    private final List<OrderLine> lines;
    private final BigDecimal totalAmount;
    private final Instant createdAt;
    private OrderStatus status;

    private Order(UUID id,
                  UUID userId,
                  List<OrderLine> lines,
                  BigDecimal totalAmount,
                  Instant createdAt,
                  OrderStatus status) {

        this.id = Objects.requireNonNull(id, "id is required");
        this.userId = Objects.requireNonNull(userId, "userId is required");
        this.lines = List.copyOf(Objects.requireNonNull(lines, "lines is required"));
        this.totalAmount = Objects.requireNonNull(totalAmount, "totalAmount is required");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt is required");
        this.status = Objects.requireNonNull(status, "status is required");
    }

    /**
     * Factory para una nueva orden (normalmente desde carrito).
     * Estado inicial: PENDING_STOCK.
     */
    public static Order placeNewOrder(UUID userId, List<OrderLine> lines) {
        if (userId == null) {
            throw new IllegalArgumentException("userId is required");
        }
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one line");
        }

        BigDecimal total = lines.stream()
                .map(OrderLine::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new Order(
                UUID.randomUUID(),
                userId,
                lines,
                total,
                Instant.now(),
                OrderStatus.PENDING_STOCK
        );
    }

    /**
     * Factory para reconstruir una orden existente desde persistencia.
     * (la usaremos desde OrderEntity.toDomain).
     */
    public static Order reconstruct(UUID id,
                                    UUID userId,
                                    List<OrderLine> lines,
                                    BigDecimal totalAmount,
                                    Instant createdAt,
                                    OrderStatus status) {
        return new Order(id, userId, lines, totalAmount, createdAt, status);
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public List<OrderLine> getLines() {
        return lines;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public OrderStatus getStatus() {
        return status;
    }

    // Transiciones de estado (usaremos luego con eventos Stock/Payments/Shipping)

    public void markWaitingPayment() {
        this.status = OrderStatus.WAITING_PAYMENT;
    }

    public void markPaid() {
        this.status = OrderStatus.PAID;
    }

    public void markShipped() {
        this.status = OrderStatus.SHIPPED;
    }

    public void markDelivered() {
        this.status = OrderStatus.DELIVERED;
    }

    public void cancel() {
        this.status = OrderStatus.CANCELLED;
    }

    public void reject() {
        this.status = OrderStatus.REJECTED;
    }
}
