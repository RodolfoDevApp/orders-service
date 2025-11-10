package com.eventshop.orders.orders_service.infrastructure.persistence.order;

import com.eventshop.orders.orders_service.domain.order.OrderLine;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * JPA model for "order_lines" table (order detail).
 */
@Entity
@Table(name = "order_lines")
public class OrderLineEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private OrderEntity order;

    @Column(name = "sku", nullable = false, length = 200)
    private String sku;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Column(name = "unit_price", nullable = false, precision = 18, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "line_total", nullable = false, precision = 18, scale = 2)
    private BigDecimal lineTotal;

    protected OrderLineEntity() {
        // for JPA
    }

    public OrderLineEntity(UUID id,
                           OrderEntity order,
                           String sku,
                           int quantity,
                           BigDecimal unitPrice,
                           BigDecimal lineTotal) {
        this.id = id;
        this.order = order;
        this.sku = sku;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.lineTotal = lineTotal;
    }

    public UUID getId() {
        return id;
    }

    public OrderEntity getOrder() {
        return order;
    }

    public String getSku() {
        return sku;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getLineTotal() {
        return lineTotal;
    }

    public void setOrder(OrderEntity order) {
        this.order = order;
    }

    public static OrderLineEntity fromDomain(OrderEntity orderEntity, OrderLine line) {
        return new OrderLineEntity(
                UUID.randomUUID(),
                orderEntity,
                line.getSku(),
                line.getQuantity(),
                line.getUnitPrice(),
                line.getLineTotal()
        );
    }

    public OrderLine toDomain() {
        return new OrderLine(
                this.sku,
                this.quantity,
                this.unitPrice
        );
    }
}
