package com.eventshop.orders.orders_service.application.ports.out;

import com.eventshop.orders.orders_service.domain.order.Order;
import com.eventshop.orders.orders_service.domain.order.OrderStatus;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {

    void save(Order order);

    Optional<Order> findById(UUID id);

    List<Order> findPage(int page,
                         int pageSize,
                         UUID userId,
                         OrderStatus status,
                         Instant fromCreatedAt,
                         Instant toCreatedAt);

    long countFiltered(UUID userId,
                       OrderStatus status,
                       Instant fromCreatedAt,
                       Instant toCreatedAt);
}
