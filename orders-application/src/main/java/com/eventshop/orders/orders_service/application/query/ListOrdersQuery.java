package com.eventshop.orders.orders_service.application.query;

import com.eventshop.orders.orders_service.domain.order.OrderStatus;

import java.time.Instant;
import java.util.UUID;

public class ListOrdersQuery {

    private final int page;
    private final int pageSize;
    private final UUID userId;
    private final OrderStatus status;
    private final Instant fromCreatedAt;
    private final Instant toCreatedAt;

    public ListOrdersQuery(int page,
                           int pageSize,
                           UUID userId,
                           OrderStatus status,
                           Instant fromCreatedAt,
                           Instant toCreatedAt) {
        this.page = Math.max(page, 0);
        this.pageSize = Math.max(pageSize, 1);
        this.userId = userId;
        this.status = status;
        this.fromCreatedAt = fromCreatedAt;
        this.toCreatedAt = toCreatedAt;
    }

    public int getPage() {
        return page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public UUID getUserId() {
        return userId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Instant getFromCreatedAt() {
        return fromCreatedAt;
    }

    public Instant getToCreatedAt() {
        return toCreatedAt;
    }
}
