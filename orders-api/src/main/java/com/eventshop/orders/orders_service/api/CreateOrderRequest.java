package com.eventshop.orders.orders_service.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class CreateOrderRequest {

    @NotNull
    private UUID userId;

    // Campos legacy (single-line). Se dejan por compatibilidad,
    // pero ya no se validan con Bean Validation.
    private String sku;
    private int quantity;
    private BigDecimal unitPrice;

    // Nuevo: lista de items para orden multi-linea
    @Valid
    private List<OrderItemRequest> items;

    public UUID getUserId() {
        return userId;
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

    public List<OrderItemRequest> getItems() {
        return items;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public void setItems(List<OrderItemRequest> items) {
        this.items = items;
    }
}
