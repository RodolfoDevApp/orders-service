package com.eventshop.orders.orders_service.application.query;

import com.eventshop.orders.orders_service.application.ports.out.OrderRepository;
import com.eventshop.orders.orders_service.domain.order.Order;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class GetOrderService {

    private final OrderRepository orderRepository;

    public GetOrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Optional<Order> handle(GetOrderQuery query) {
        return orderRepository.findById(query.getOrderId());
    }
}
