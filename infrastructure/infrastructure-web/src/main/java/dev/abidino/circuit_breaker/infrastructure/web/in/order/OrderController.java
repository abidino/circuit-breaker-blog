package dev.abidino.circuit_breaker.infrastructure.web.in.order;

import dev.abidino.circuit_breaker.domain.model.Order;
import dev.abidino.circuit_breaker.domain.port.input.CreateOrderUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;

    public OrderController(CreateOrderUseCase createOrderUseCase) {
        this.createOrderUseCase = createOrderUseCase;
    }

    @PostMapping
    public ResponseEntity<CreateOrderResponse> createOrder(@RequestBody CreateOrderRequest request) {
        Order order = createOrderUseCase.createOrder(request.productName(), request.quantity());

        CreateOrderResponse response = new CreateOrderResponse(
                order.getOrderId(),
                order.getProductName(),
                order.getQuantity(),
                order.getStatus().name()
        );

        return ResponseEntity
                .created(URI.create("/api/v1/orders/" + order.getOrderId()))
                .body(response);
    }
}
