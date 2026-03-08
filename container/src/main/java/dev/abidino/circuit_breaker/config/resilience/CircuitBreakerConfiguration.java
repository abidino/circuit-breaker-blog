package dev.abidino.circuit_breaker.config.resilience;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.core.registry.EntryAddedEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class CircuitBreakerConfiguration {

    private final CircuitBreakerProperties properties;

    public CircuitBreakerConfiguration(CircuitBreakerProperties properties) {
        this.properties = properties;
    }

    @Bean
    public CircuitBreakerRegistry circuitBreakerRegistry() {
        CircuitBreakerConfig defaultConfig = CircuitBreakerConfig.custom()
                .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.valueOf(properties.getSlidingWindowType()))
                .slidingWindowSize(properties.getSlidingWindowSize())
                .minimumNumberOfCalls(properties.getMinimumNumberOfCalls())
                .failureRateThreshold(properties.getFailureRateThreshold())
                .slowCallRateThreshold(properties.getSlowCallRateThreshold())
                .slowCallDurationThreshold(Duration.ofSeconds(properties.getSlowCallDurationThresholdSeconds()))
                .waitDurationInOpenState(Duration.ofSeconds(properties.getWaitDurationInOpenStateSeconds()))
                .automaticTransitionFromOpenToHalfOpenEnabled(true)
                .permittedNumberOfCallsInHalfOpenState(properties.getPermittedNumberOfCallsInHalfOpenState())
                .maxWaitDurationInHalfOpenState(Duration.ofSeconds(properties.getMaxWaitDurationInHalfOpenStateSeconds()))
                .build();

        CircuitBreakerRegistry registry = CircuitBreakerRegistry.of(defaultConfig);
        registry.getEventPublisher().onEntryAdded(this::addCircuitBreakerEventListeners);
        return registry;
    }

    private void addCircuitBreakerEventListeners(EntryAddedEvent<CircuitBreaker> event) {
        CircuitBreaker circuitBreaker = event.getAddedEntry();
        circuitBreaker.getEventPublisher()
                .onStateTransition(stateEvent -> {
                })
                .onSuccess(successEvent -> {
                })
                .onError(errorEvent -> {
                })
                .onIgnoredError(ignoredEvent -> {
                })
                .onCallNotPermitted(notPermittedEvent -> {
                })
                .onFailureRateExceeded(failureRateEvent -> {
                })
                .onSlowCallRateExceeded(slowCallEvent -> {
                });
    }
}
