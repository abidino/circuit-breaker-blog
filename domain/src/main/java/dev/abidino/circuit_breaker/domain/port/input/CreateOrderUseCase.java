package dev.abidino.circuit_breaker.domain.port.input;

import dev.abidino.circuit_breaker.domain.model.Order;

public interface CreateOrderUseCase {

    Order createOrder(String productName, int quantity);
}

