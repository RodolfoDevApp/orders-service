package com.eventshop.orders.orders_service.api;

import com.eventshop.orders.orders_service.api.OrderDetailDto;
import com.eventshop.orders.orders_service.application.order.CancelOrderCommand;
import com.eventshop.orders.orders_service.application.order.CancelOrderService;
import com.eventshop.orders.orders_service.domain.order.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderCancellationController {

    private final CancelOrderService cancelOrderService;
    private final String serviceName = "orders-service";

    public OrderCancellationController(CancelOrderService cancelOrderService) {
        this.cancelOrderService = cancelOrderService;
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<OrderDetailDto>> cancelOrder(@PathVariable("id") UUID id) {
        CancelOrderCommand command = new CancelOrderCommand(id);

        Optional<Order> maybeOrder = cancelOrderService.handle(command);

        if (maybeOrder.isEmpty()) {
            ApiResponse<OrderDetailDto> body =
                    ApiResponseFactory.error(
                            HttpStatus.NOT_FOUND,
                            "order not found",
                            null,
                            serviceName
                    );

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
        }

        OrderDetailDto dto = OrderDetailDto.fromDomain(maybeOrder.get());

        ApiResponse<OrderDetailDto> body =
                ApiResponseFactory.success(
                        200,
                        "order cancelled",
                        dto,
                        null,
                        serviceName
                );

        return ResponseEntity.ok(body);
    }
}
