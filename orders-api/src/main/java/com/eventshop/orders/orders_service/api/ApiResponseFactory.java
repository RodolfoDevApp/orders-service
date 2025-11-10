package com.eventshop.orders.orders_service.api;

import org.slf4j.MDC;
import org.springframework.http.HttpStatus;

import java.util.UUID;

public final class ApiResponseFactory {

    private ApiResponseFactory() { }

    public static <T> ApiResponse<T> success(int status,
                                             String message,
                                             T data,
                                             Object meta,
                                             String service) {

        String traceId = currentTraceId();
        return new ApiResponse<>(true, status, message, data, meta, traceId, service);
    }

    public static <T> ApiResponse<T> error(HttpStatus status,
                                           String message,
                                           Object meta,
                                           String service) {

        String traceId = currentTraceId();
        return new ApiResponse<>(false, status.value(), message, null, meta, traceId, service);
    }

    private static String currentTraceId() {
        String traceId = MDC.get("traceId");
        if (traceId == null || traceId.isBlank()) {
            traceId = UUID.randomUUID().toString();
            MDC.put("traceId", traceId);
        }
        return traceId;
    }
}
