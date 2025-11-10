package com.eventshop.orders.orders_service.application.cart;

import com.eventshop.messaging.core.abstractions.EventHandler;
import com.eventshop.orders.orders_service.application.order.PlaceOrderCommand;
import com.eventshop.orders.orders_service.application.order.PlaceOrderService;
import com.eventshop.orders.orders_service.integration.cart.CartCheckedOut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Component
public class CartCheckedOutHandler implements EventHandler<CartCheckedOut> {

    private static final Logger log = LoggerFactory.getLogger(CartCheckedOutHandler.class);

    private final PlaceOrderService placeOrderService;

    public CartCheckedOutHandler(PlaceOrderService placeOrderService) {
        this.placeOrderService = placeOrderService;
    }

    @Override
    @Transactional
    public CompletableFuture<Void> handleAsync(CartCheckedOut event) {
        // Map cart lines to PlaceOrderCommand.Line
        List<PlaceOrderCommand.Line> lines = event.getLines().stream()
                .map(line -> new PlaceOrderCommand.Line(
                        line.getSku(),
                        line.getQuantity()
                ))
                .collect(Collectors.toList());

        PlaceOrderCommand command = new PlaceOrderCommand(
                event.getUserId(),
                lines
        );

        // Reuse the same use case as API POST /orders
        var orderId = placeOrderService.handle(command);

        log.info("[CartCheckedOutHandler] Created order {} from cart {}", orderId, event.getCartId());

        return CompletableFuture.completedFuture(null);
    }
}
