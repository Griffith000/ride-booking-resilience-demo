package com.example.bookingservice.dto;

public record DriverMatchRequest(
        String riderName,
        String pickupLocation,
        String dropoffLocation
) {
}
