package com.example.bookingservice.controller;

import com.example.bookingservice.dto.BulkheadStatusResponse;
import com.example.bookingservice.dto.CircuitBreakerStatusResponse;
import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadRegistry;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rides/resilience")
public class ResilienceController {

    private final CircuitBreakerRegistry circuitBreakerRegistry;
    private final BulkheadRegistry bulkheadRegistry;

    public ResilienceController(
            CircuitBreakerRegistry circuitBreakerRegistry,
            BulkheadRegistry bulkheadRegistry
    ) {
        this.circuitBreakerRegistry = circuitBreakerRegistry;
        this.bulkheadRegistry = bulkheadRegistry;
    }

    @GetMapping("/circuit-breaker")
    public CircuitBreakerStatusResponse circuitBreakerStatus() {
        io.github.resilience4j.circuitbreaker.CircuitBreaker circuitBreaker =
                circuitBreakerRegistry.circuitBreaker("driverService");
        io.github.resilience4j.circuitbreaker.CircuitBreaker.Metrics metrics = circuitBreaker.getMetrics();

        return new CircuitBreakerStatusResponse(
                circuitBreaker.getName(),
                circuitBreaker.getState().name(),
                metrics.getFailureRate(),
                metrics.getNumberOfBufferedCalls(),
                metrics.getNumberOfFailedCalls(),
                metrics.getNumberOfSuccessfulCalls(),
                metrics.getNumberOfNotPermittedCalls()
        );
    }

    @GetMapping("/bulkhead")
    public BulkheadStatusResponse bulkheadStatus() {
        Bulkhead bulkhead = bulkheadRegistry.bulkhead("driverServiceBulkhead");

        return new BulkheadStatusResponse(
                bulkhead.getName(),
                bulkhead.getBulkheadConfig().getMaxConcurrentCalls(),
                bulkhead.getMetrics().getAvailableConcurrentCalls()
        );
    }
}
