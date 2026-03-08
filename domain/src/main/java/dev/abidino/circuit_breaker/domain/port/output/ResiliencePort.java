package dev.abidino.circuit_breaker.domain.port.output;

import dev.abidino.circuit_breaker.domain.model.valueobjects.ResilienceConfigOverride;

import java.util.function.Supplier;

public interface ResiliencePort {
    <T> T execute(String key, Supplier<T> supplier);

    <T> T execute(String key, ResilienceConfigOverride configOverride, Supplier<T> supplier);

    boolean isOpen(String key);

    String getState(String key);
}

