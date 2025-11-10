package com.eventshop.orders.orders_service.infrastructure.outbox;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "outbox.dispatcher")
public class OutboxDispatcherProperties {

    /**
     * Máximo número de reintentos antes de dejar de procesar un mensaje.
     */
    private int maxRetryCount = 5;

    /**
     * Tamaño máximo del batch por ciclo.
     */
    private int batchSize = 100;

    /**
     * Intervalo entre ejecuciones en milisegundos (lo usa el scheduler).
     */
    private long delayMs = 5000;

    public int maxRetryCount() {
        return maxRetryCount;
    }

    public void setMaxRetryCount(int maxRetryCount) {
        this.maxRetryCount = maxRetryCount;
    }

    public int batchSize() {
        return batchSize;
    }

    public void setBatchSize(int batchSize) {
        this.batchSize = batchSize;
    }

    public long delayMs() {
        return delayMs;
    }

    public void setDelayMs(long delayMs) {
        this.delayMs = delayMs;
    }
}
