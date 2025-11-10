package com.eventshop.orders.orders_service.domain.order;

public enum OrderStatus {
    PENDING_STOCK,   // Orden creada, esperando decision de stock
    WAITING_PAYMENT, // Stock reservado, pendiente de pago
    PAID,            // Pago exitoso, lista para envio
    SHIPPED,         // Enviada
    DELIVERED,       // Entregada / completada
    CANCELLED,       // Cancelada (por usuario o fallo de pago)
    REJECTED         // Rechazada (tipicamente por falta de stock)
}
