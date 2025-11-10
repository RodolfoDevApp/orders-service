package com.eventshop.orders.orders_service.application.order;

import java.util.Objects;
import java.util.UUID;

public class CancelOrderCommand {

    private final UUID orderId;

    public CancelOrderCommand(UUID orderId) {
        this.orderId = Objects.requireNonNull(orderId, "orderId must not be null");
    }

    public UUID getOrderId() {
        return orderId;
    }
}
