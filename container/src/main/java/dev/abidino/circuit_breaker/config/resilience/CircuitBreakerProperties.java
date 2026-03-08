package dev.abidino.circuit_breaker.config.resilience;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "circuit-breaker")
public class CircuitBreakerProperties {

    private String slidingWindowType;
    private int slidingWindowSize;
    private int minimumNumberOfCalls;
    private float failureRateThreshold;
    private float slowCallRateThreshold;
    private int slowCallDurationThresholdSeconds;
    private int waitDurationInOpenStateSeconds;
    private int permittedNumberOfCallsInHalfOpenState;
    private int maxWaitDurationInHalfOpenStateSeconds;

    public String getSlidingWindowType() {
        return slidingWindowType;
    }

    public void setSlidingWindowType(String slidingWindowType) {
        this.slidingWindowType = slidingWindowType;
    }

    public int getSlidingWindowSize() {
        return slidingWindowSize;
    }

    public void setSlidingWindowSize(int slidingWindowSize) {
        this.slidingWindowSize = slidingWindowSize;
    }

    public int getMinimumNumberOfCalls() {
        return minimumNumberOfCalls;
    }

    public void setMinimumNumberOfCalls(int minimumNumberOfCalls) {
        this.minimumNumberOfCalls = minimumNumberOfCalls;
    }

    public float getFailureRateThreshold() {
        return failureRateThreshold;
    }

    public void setFailureRateThreshold(float failureRateThreshold) {
        this.failureRateThreshold = failureRateThreshold;
    }

    public float getSlowCallRateThreshold() {
        return slowCallRateThreshold;
    }

    public void setSlowCallRateThreshold(float slowCallRateThreshold) {
        this.slowCallRateThreshold = slowCallRateThreshold;
    }

    public int getSlowCallDurationThresholdSeconds() {
        return slowCallDurationThresholdSeconds;
    }

    public void setSlowCallDurationThresholdSeconds(int slowCallDurationThresholdSeconds) {
        this.slowCallDurationThresholdSeconds = slowCallDurationThresholdSeconds;
    }

    public int getWaitDurationInOpenStateSeconds() {
        return waitDurationInOpenStateSeconds;
    }

    public void setWaitDurationInOpenStateSeconds(int waitDurationInOpenStateSeconds) {
        this.waitDurationInOpenStateSeconds = waitDurationInOpenStateSeconds;
    }

    public int getPermittedNumberOfCallsInHalfOpenState() {
        return permittedNumberOfCallsInHalfOpenState;
    }

    public void setPermittedNumberOfCallsInHalfOpenState(int permittedNumberOfCallsInHalfOpenState) {
        this.permittedNumberOfCallsInHalfOpenState = permittedNumberOfCallsInHalfOpenState;
    }

    public int getMaxWaitDurationInHalfOpenStateSeconds() {
        return maxWaitDurationInHalfOpenStateSeconds;
    }

    public void setMaxWaitDurationInHalfOpenStateSeconds(int maxWaitDurationInHalfOpenStateSeconds) {
        this.maxWaitDurationInHalfOpenStateSeconds = maxWaitDurationInHalfOpenStateSeconds;
    }
}
