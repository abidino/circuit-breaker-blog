package dev.abidino.circuit_breaker.infrastructure.resilience;

import dev.abidino.circuit_breaker.domain.exception.ExternalServiceException;
import dev.abidino.circuit_breaker.domain.exception.OrderDomainException;
import dev.abidino.circuit_breaker.domain.model.valueobjects.ResilienceConfigOverride;
import dev.abidino.circuit_breaker.domain.port.output.ResiliencePort;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;

import java.util.function.Supplier;

public class CircuitBreakerAdapter implements ResiliencePort {

    private final CircuitBreakerRegistry circuitBreakerRegistry;

    public CircuitBreakerAdapter(CircuitBreakerRegistry circuitBreakerRegistry) {
        this.circuitBreakerRegistry = circuitBreakerRegistry;
    }

    @Override
    public <T> T execute(String key, Supplier<T> supplier) {
        return execute(key, null, supplier);
    }

    @Override
    public <T> T execute(String key, ResilienceConfigOverride configOverride, Supplier<T> supplier) {
        CircuitBreaker circuitBreaker = getOrCreateCircuitBreaker(key, configOverride);
        try {
            return circuitBreaker.executeSupplier(supplier);
        } catch (CallNotPermittedException e) {
            throw new OrderDomainException("Service is currently unavailable due to high failure rate. Please try again later.");
        }
    }

    @Override
    public boolean isOpen(String key) {
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker(key);
        return circuitBreaker.getState() == CircuitBreaker.State.OPEN;
    }

    @Override
    public String getState(String key) {
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker(key);
        return circuitBreaker.getState().name();
    }

    private CircuitBreaker getOrCreateCircuitBreaker(String key, ResilienceConfigOverride configOverride) {
        return circuitBreakerRegistry.circuitBreaker(key, () -> {
            CircuitBreakerConfig baseConfig = circuitBreakerRegistry.getDefaultConfig();
            if (configOverride != null) {
                baseConfig = overrideBaseConfig(configOverride, baseConfig);
            }
            return addCustomExceptionHandling(baseConfig);
        });
    }

    private CircuitBreakerConfig overrideBaseConfig(ResilienceConfigOverride configOverride, CircuitBreakerConfig baseConfig) {
        CircuitBreakerConfig.Builder builder = CircuitBreakerConfig.from(baseConfig);

        if (configOverride.getSlidingWindowType() != null) {
            builder.slidingWindowType(CircuitBreakerConfig.SlidingWindowType.valueOf(configOverride.getSlidingWindowType()));
        }
        if (configOverride.getSlidingWindowSize() > 0) {
            builder.slidingWindowSize(configOverride.getSlidingWindowSize());
        }
        if (configOverride.getMinimumNumberOfCalls() > 0) {
            builder.minimumNumberOfCalls(configOverride.getMinimumNumberOfCalls());
        }
        if (configOverride.getFailureRateThreshold() > 0) {
            builder.failureRateThreshold(configOverride.getFailureRateThreshold());
        }
        if (configOverride.getSlowCallRateThreshold() > 0) {
            builder.slowCallRateThreshold(configOverride.getSlowCallRateThreshold());
        }
        if (configOverride.getSlowCallDurationThresholdSeconds() > 0) {
            builder.slowCallDurationThreshold(java.time.Duration.ofSeconds(configOverride.getSlowCallDurationThresholdSeconds()));
        }
        if (configOverride.getWaitDurationInOpenStateSeconds() > 0) {
            builder.waitDurationInOpenState(java.time.Duration.ofSeconds(configOverride.getWaitDurationInOpenStateSeconds()));
        }
        if (configOverride.getPermittedNumberOfCallsInHalfOpenState() > 0) {
            builder.permittedNumberOfCallsInHalfOpenState(configOverride.getPermittedNumberOfCallsInHalfOpenState());
        }
        if (configOverride.getMaxWaitDurationInHalfOpenStateSeconds() > 0) {
            builder.maxWaitDurationInHalfOpenState(java.time.Duration.ofSeconds(configOverride.getMaxWaitDurationInHalfOpenStateSeconds()));
        }

        baseConfig = builder.build();
        return baseConfig;
    }

    private CircuitBreakerConfig addCustomExceptionHandling(CircuitBreakerConfig config) {
        return CircuitBreakerConfig.from(config)
                .recordException(throwable -> throwable instanceof ExternalServiceException)
                .build();
    }
}
