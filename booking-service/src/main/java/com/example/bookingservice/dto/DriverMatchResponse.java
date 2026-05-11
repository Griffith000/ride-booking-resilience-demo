package com.example.bookingservice.dto;

public record DriverMatchResponse(
        String driverId,
        String driverName,
        String eta
) {
}
