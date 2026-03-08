package dev.abidino.circuit_breaker.application.service;

import dev.abidino.circuit_breaker.domain.model.Order;
import dev.abidino.circuit_breaker.domain.port.input.CreateOrderUseCase;
import dev.abidino.circuit_breaker.domain.port.output.ResiliencePort;
import dev.abidino.circuit_breaker.domain.port.output.SendOrderConnector;

import java.util.UUID;

public class CreateOrderService implements CreateOrderUseCase {

    private final SendOrderConnector sendOrderConnector;
    private final ResiliencePort resiliencePort;
    private static final String resilienceKey = UUID.randomUUID().toString();

    public CreateOrderService(SendOrderConnector sendOrderConnector, ResiliencePort resiliencePort) {
        this.sendOrderConnector = sendOrderConnector;
        this.resiliencePort = resiliencePort;
    }

    @Override
    public Order createOrder(String productName, int quantity) {
        Order order = Order.create(productName, quantity);
        resiliencePort.execute(resilienceKey, () -> {
            sendOrderConnector.sendOrder(order);
            return null;
        });
        order.markAsSent();
        return order;
    }
}

