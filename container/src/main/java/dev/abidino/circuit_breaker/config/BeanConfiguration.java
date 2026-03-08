package dev.abidino.circuit_breaker.config;


import dev.abidino.circuit_breaker.application.service.CreateOrderService;
import dev.abidino.circuit_breaker.domain.port.output.ResiliencePort;
import dev.abidino.circuit_breaker.domain.port.output.SendOrderConnector;
import dev.abidino.circuit_breaker.infrastructure.resilience.CircuitBreakerAdapter;
import dev.abidino.circuit_breaker.infrastructure.web.out.ExternalOrderAdapter;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class BeanConfiguration {

    @Bean
    public CreateOrderService orderService(SendOrderConnector sendOrderConnector, ResiliencePort resiliencePort) {
        return new CreateOrderService(sendOrderConnector, resiliencePort);
    }

    @Bean
    public SendOrderConnector sendOrderConnector(RestClient restClient) {
        return new ExternalOrderAdapter(restClient);
    }

    @Bean
    public RestClient restClient() {
        return RestClient.create();
    }

    @Bean
    public ResiliencePort resiliencePort(CircuitBreakerRegistry circuitBreakerRegistry) {
        return new CircuitBreakerAdapter(circuitBreakerRegistry);
    }
}

