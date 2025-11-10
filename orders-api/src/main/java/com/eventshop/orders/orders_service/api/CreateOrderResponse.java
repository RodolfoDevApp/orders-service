package com.eventshop.orders.orders_service.api;

import java.util.UUID;

public class CreateOrderResponse {

    private final UUID orderId;

    public CreateOrderResponse(UUID orderId) {
        this.orderId = orderId;
    }

    public UUID getOrderId() {
        return orderId;
    }
}
