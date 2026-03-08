package dev.abidino.circuit_breaker.infrastructure.web.in.order;

public record CreateOrderRequest(String productName, int quantity) {
}
