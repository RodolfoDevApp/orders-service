package com.eventshop.orders.orders_service.api;

import com.eventshop.orders.orders_service.application.order.PlaceOrderCommand;
import com.eventshop.orders.orders_service.application.order.PlaceOrderService;
import com.eventshop.orders.orders_service.application.query.GetOrderQuery;
import com.eventshop.orders.orders_service.application.query.GetOrderService;
import com.eventshop.orders.orders_service.application.query.ListOrdersQuery;
import com.eventshop.orders.orders_service.application.query.ListOrdersService;
import com.eventshop.orders.orders_service.domain.order.Order;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrdersController {

    private final PlaceOrderService placeOrderService;
    private final ListOrdersService listOrdersService;
    private final GetOrderService getOrderService;
    private final MeterRegistry meterRegistry;
    private final String serviceName = "orders-service";

    public OrdersController(PlaceOrderService placeOrderService,
                            ListOrdersService listOrdersService,
                            GetOrderService getOrderService,
                            MeterRegistry meterRegistry) {
        this.placeOrderService = placeOrderService;
        this.listOrdersService = listOrdersService;
        this.getOrderService = getOrderService;
        this.meterRegistry = meterRegistry;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CreateOrderResponse>> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            Principal principal
    ) {
        UUID userId = request.getUserId();

        // TODO: future: get userId from principal if request.userId is null

        List<PlaceOrderCommand.Line> lines;

        if (request.getItems() != null && !request.getItems().isEmpty()) {
            lines = request.getItems()
                    .stream()
                    .map(item -> new PlaceOrderCommand.Line(
                            item.getSku(),
                            item.getQuantity()
                    ))
                    .collect(Collectors.toList());
        } else {
            String sku = request.getSku();
            int quantity = request.getQuantity();

            if (sku == null || sku.isBlank()) {
                throw new IllegalArgumentException("sku is required when items list is empty");
            }
            if (quantity <= 0) {
                throw new IllegalArgumentException("quantity must be greater than 0 when items list is empty");
            }

            lines = List.of(new PlaceOrderCommand.Line(sku, quantity));
        }

        PlaceOrderCommand command = new PlaceOrderCommand(userId, lines);

        UUID orderId = placeOrderService.handle(command);

        if (meterRegistry != null) {
            meterRegistry.counter("orders_created_total").increment();
        }

        CreateOrderResponse payload = new CreateOrderResponse(orderId);
        ApiResponse<CreateOrderResponse> body =
                ApiResponseFactory.success(
                        HttpStatus.CREATED.value(),
                        "order created",
                        payload,
                        null,
                        serviceName
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<OrderSummaryDto>>> listOrders(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "pageSize", defaultValue = "20") int pageSize,
            @RequestParam(name = "userId", required = false) UUID userId,
            @RequestParam(name = "status", required = false) com.eventshop.orders.orders_service.domain.order.OrderStatus status,
            @RequestParam(name = "from", required = false)
            @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
            java.time.LocalDate from,
            @RequestParam(name = "to", required = false)
            @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
            java.time.LocalDate to
    ) {
        int pageIndex = Math.max(page - 1, 0);

        java.time.Instant fromInstant = null;
        java.time.Instant toInstant = null;

        if (from != null) {
            fromInstant = from.atStartOfDay(java.time.ZoneOffset.UTC).toInstant();
        }
        if (to != null) {
            // fin del día inclusive
            toInstant = to.plusDays(1).atStartOfDay(java.time.ZoneOffset.UTC).toInstant();
        }

        ListOrdersQuery query = new ListOrdersQuery(
                pageIndex,
                pageSize,
                userId,
                status,
                fromInstant,
                toInstant
        );

        ListOrdersService.Result result = listOrdersService.handle(query);

        List<OrderSummaryDto> items = result.orders()
                .stream()
                .map(OrderSummaryDto::fromDomain)
                .collect(java.util.stream.Collectors.toList());

        PaginationMeta meta = new PaginationMeta(page, pageSize, result.totalItems());

        ApiResponse<List<OrderSummaryDto>> body =
                ApiResponseFactory.success(200, "ok", items, meta, serviceName);

        return ResponseEntity.ok(body);
    }


    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderDetailDto>> getOrderById(
            @PathVariable("id") UUID id
    ) {
        GetOrderQuery query = new GetOrderQuery(id);
        Optional<Order> maybeOrder = getOrderService.handle(query);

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
                        "ok",
                        dto,
                        null,
                        serviceName
                );

        return ResponseEntity.ok(body);
    }
}
