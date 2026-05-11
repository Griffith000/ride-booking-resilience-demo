package com.example.bookingservice.dto;

public record RideBookingResponse(
        String bookingId,
        BookingStatus status,
        String message,
        String riderName,
        String pickupLocation,
        String dropoffLocation,
        String driverId,
        String driverName
) {
}
