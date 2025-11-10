package com.eventshop.orders.orders_service.infrastructure.persistence.order;

import com.eventshop.orders.orders_service.domain.order.Order;
import com.eventshop.orders.orders_service.domain.order.OrderLine;
import com.eventshop.orders.orders_service.domain.order.OrderStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * JPA model for "orders" table (order header only).
 * Detail lines live in "order_lines" table.
 */
@Entity
@Table(name = "orders")
public class OrderEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "total_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private OrderStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<OrderLineEntity> lines = new ArrayList<>();

    protected OrderEntity() {
        // for JPA
    }

    public OrderEntity(UUID id,
                       UUID userId,
                       BigDecimal totalAmount,
                       OrderStatus status,
                       Instant createdAt) {
        this.id = id;
        this.userId = userId;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<OrderLineEntity> getLines() {
        return lines;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public void setLines(List<OrderLineEntity> lines) {
        this.lines = lines;
    }

    // Domain <-> entity mapping

    public static OrderEntity fromDomain(Order order) {
        List<OrderLine> domainLines = order.getLines();
        if (domainLines == null || domainLines.isEmpty()) {
            throw new IllegalStateException("Order must have at least one line to persist");
        }

        OrderEntity entity = new OrderEntity(
                order.getId(),
                order.getUserId(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt()
        );

        List<OrderLineEntity> lineEntities = new ArrayList<>();
        for (OrderLine line : domainLines) {
            OrderLineEntity lineEntity = OrderLineEntity.fromDomain(entity, line);
            lineEntities.add(lineEntity);
        }
        entity.setLines(lineEntities);

        return entity;
    }

    public Order toDomain() {
        if (lines == null || lines.isEmpty()) {
            throw new IllegalStateException(
                    "Order " + id + " has no detail lines in order_lines"
            );
        }

        List<OrderLine> domainLines = new ArrayList<>();
        for (OrderLineEntity lineEntity : lines) {
            domainLines.add(lineEntity.toDomain());
        }

        return Order.reconstruct(
                this.id,
                this.userId,
                domainLines,
                this.totalAmount,
                this.createdAt,
                this.status
        );
    }
}
