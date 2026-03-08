package dev.abidino.circuit_breaker.infrastructure.web.out;

import dev.abidino.circuit_breaker.domain.exception.ExternalServiceException;
import dev.abidino.circuit_breaker.domain.model.Order;
import dev.abidino.circuit_breaker.domain.port.output.SendOrderConnector;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.Random;

public class ExternalOrderAdapter implements SendOrderConnector {

    private final RestClient restClient;
    private final Random random = new Random();

    public ExternalOrderAdapter(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public void sendOrder(Order order) {
        try {
            String status = random.nextBoolean() ? "success" : "fail";
            restClient.get()
                    .uri("http://localhost:8080/api/v1/mocks?status=" + status)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpServerErrorException e) {
            // 5xx: External service error → circuit breaker should record this
            throw new ExternalServiceException("External service returned server error: " + e.getStatusCode(), e);
        } catch (ResourceAccessException e) {
            // Timeout, connection refused → External service error → circuit breaker should record this
            throw new ExternalServiceException("External service is unreachable", e);
        } catch (HttpClientErrorException e) {
            // 4xx: Client-side error (bad request on our side) → circuit breaker should NOT record this
            throw new IllegalArgumentException("Client error while sending order: " + e.getStatusCode(), e);
        } catch (Exception e) {
            // Other unexpected errors (serialization, etc.) → our fault → circuit breaker should NOT record this
            throw new RuntimeException("Unexpected error while sending order", e);
        }
    }
}

