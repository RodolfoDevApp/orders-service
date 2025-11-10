package com.eventshop.orders.orders_service.application.query;

import com.eventshop.orders.orders_service.application.ports.out.OrderRepository;
import com.eventshop.orders.orders_service.domain.order.Order;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListOrdersService {

    private final OrderRepository orderRepository;

    public ListOrdersService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Result handle(ListOrdersQuery query) {
        List<Order> orders = orderRepository.findPage(
                query.getPage(),
                query.getPageSize(),
                query.getUserId(),
                query.getStatus(),
                query.getFromCreatedAt(),
                query.getToCreatedAt()
        );

        long totalItems = orderRepository.countFiltered(
                query.getUserId(),
                query.getStatus(),
                query.getFromCreatedAt(),
                query.getToCreatedAt()
        );

        return new Result(orders, totalItems);
    }

    public static class Result {
        private final List<Order> orders;
        private final long totalItems;

        public Result(List<Order> orders, long totalItems) {
            this.orders = orders;
            this.totalItems = totalItems;
        }

        public List<Order> orders() {
            return orders;
        }

        public long totalItems() {
            return totalItems;
        }
    }
}
