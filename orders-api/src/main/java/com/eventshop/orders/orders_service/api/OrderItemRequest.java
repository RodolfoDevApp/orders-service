package com.eventshop.orders.orders_service.api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public class OrderItemRequest {

    @NotBlank
    private String sku;

    @Min(1)
    private int quantity;

    // Opcional: precio que mande el cliente (no se usa para calculo,
    // solo para UI si quieres). En el dominio usamos ProductSnapshot.
    private BigDecimal unitPrice;

    public String getSku() {
        return sku;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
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
}
