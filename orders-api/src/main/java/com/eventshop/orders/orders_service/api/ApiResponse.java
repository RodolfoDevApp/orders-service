package com.eventshop.orders.orders_service.api;

import java.time.Instant;

public class ApiResponse<T> {

    private final boolean success;
    private final int status;
    private final String message;
    private final T data;
    private final Object meta;
    private final String traceId;
    private final String service;
    private final Instant timestampUtc;

    public ApiResponse(boolean success,
                       int status,
                       String message,
                       T data,
                       Object meta,
                       String traceId,
                       String service) {
        this.success = success;
        this.status = status;
        this.message = message;
        this.data = data;
        this.meta = meta;
        this.traceId = traceId;
        this.service = service;
        this.timestampUtc = Instant.now();
    }

    public boolean isSuccess() {
        return success;
    }

    public int getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }

    public Object getMeta() {
        return meta;
    }

    public String getTraceId() {
        return traceId;
    }

    public String getService() {
        return service;
    }

    public Instant getTimestampUtc() {
        return timestampUtc;
    }
}
