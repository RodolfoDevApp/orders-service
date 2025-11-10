package com.eventshop.orders.orders_service.application.outbox;

import com.eventshop.messaging.core.primitives.Event;

/**
 * Puerto de salida para escribir mensajes en la outbox.
 * La implementacion concreta (JPA, etc.) vive en infrastructure.
 */
public interface OutboxWriter {

    void enqueue(Event event);
}
