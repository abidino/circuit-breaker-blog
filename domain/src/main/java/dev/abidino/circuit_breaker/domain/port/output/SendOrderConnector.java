package dev.abidino.circuit_breaker.domain.port.output;

import dev.abidino.circuit_breaker.domain.model.Order;

public interface SendOrderConnector {
    void sendOrder(Order order);
}

