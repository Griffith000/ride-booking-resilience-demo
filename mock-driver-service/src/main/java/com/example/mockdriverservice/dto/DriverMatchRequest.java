package com.example.mockdriverservice.dto;

public record DriverMatchRequest(
        String riderName,
        String pickupLocation,
        String dropoffLocation
) {
}
