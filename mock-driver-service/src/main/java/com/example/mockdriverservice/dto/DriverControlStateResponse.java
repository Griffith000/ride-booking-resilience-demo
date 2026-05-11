package com.example.mockdriverservice.dto;

public record DriverControlStateResponse(
        boolean failureEnabled,
        boolean slowEnabled,
        long requestCount,
        String message
) {
}
