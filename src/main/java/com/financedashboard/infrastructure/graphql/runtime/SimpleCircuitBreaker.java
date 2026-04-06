package com.financedashboard.infrastructure.graphql.runtime;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

public class SimpleCircuitBreaker {
    private final int failureThreshold;
    private final Duration resetTimeout;
    private final AtomicInteger failures = new AtomicInteger();
    private volatile Instant openUntil;

    public SimpleCircuitBreaker(int failureThreshold, Duration resetTimeout) {
        this.failureThreshold = failureThreshold;
        this.resetTimeout = resetTimeout;
    }

    public <T> T execute(Supplier<T> supplier) {
        if (openUntil != null && openUntil.isAfter(Instant.now())) {
            throw new IllegalStateException("Circuit breaker is open");
        }
        try {
            T value = supplier.get();
            failures.set(0);
            openUntil = null;
            return value;
        } catch (RuntimeException ex) {
            if (failures.incrementAndGet() >= failureThreshold) {
                openUntil = Instant.now().plus(resetTimeout);
            }
            throw ex;
        }
    }
}
