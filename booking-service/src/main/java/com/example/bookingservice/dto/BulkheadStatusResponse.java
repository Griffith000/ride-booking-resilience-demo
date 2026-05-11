package com.example.bookingservice.dto;

public record BulkheadStatusResponse(
        String name,
        int maxConcurrentCalls,
        int availableConcurrentCalls
) {
}
