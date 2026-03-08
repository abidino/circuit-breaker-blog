package dev.abidino.circuit_breaker.infrastructure.web.in.order;

public record CreateOrderResponse(String orderId, String productName, int quantity, String status) {
}
