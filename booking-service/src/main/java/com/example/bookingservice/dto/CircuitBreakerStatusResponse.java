package com.example.bookingservice.dto;

public record CircuitBreakerStatusResponse(
        String name,
        String state,
        float failureRate,
        int bufferedCalls,
        int failedCalls,
        int successfulCalls,
        long notPermittedCalls
) {
}
