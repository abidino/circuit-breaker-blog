package dev.abidino.circuit_breaker.domain.model;

import dev.abidino.circuit_breaker.domain.exception.OrderDomainException;

import java.util.UUID;

public class Order {

    private String orderId;
    private String productName;
    private int quantity;
    private OrderStatus status;

    private Order(String productName, int quantity) {
        validate(productName, quantity);
        this.orderId = UUID.randomUUID().toString();
        this.productName = productName;
        this.quantity = quantity;
        this.status = OrderStatus.CREATED;
    }

    public void markAsSent() {
        this.status = OrderStatus.SENT;
    }

    public void markAsFailed() {
        this.status = OrderStatus.FAILED;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void validate(String productName, int quantity) {
        if (productName == null || productName.isEmpty()) {
            throw new OrderDomainException("Product name cannot be null or empty");
        }
        if (quantity <= 0) {
            throw new OrderDomainException("Quantity must be greater than zero");
        }
    }

    public static Order create(String productName, int quantity) {
        return new Order(productName, quantity);
    }
}

