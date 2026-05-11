package com.example.mockdriverservice.dto;

public record DriverMatchResponse(
        String driverId,
        String driverName,
        String eta
) {
}
