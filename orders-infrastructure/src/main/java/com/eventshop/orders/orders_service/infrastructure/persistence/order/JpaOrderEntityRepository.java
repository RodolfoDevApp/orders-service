package com.eventshop.orders.orders_service.infrastructure.persistence.order;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaOrderEntityRepository extends JpaRepository<OrderEntity, UUID> {
}
