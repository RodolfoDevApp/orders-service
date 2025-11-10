package com.eventshop.orders.orders_service.application.query;

import java.util.Objects;
import java.util.UUID;

public class GetOrderQuery {

    private final UUID orderId;

    public GetOrderQuery(UUID orderId) {
        this.orderId = Objects.requireNonNull(orderId, "orderId is required");
    }

    public UUID getOrderId() {
        return orderId;
    }
}
