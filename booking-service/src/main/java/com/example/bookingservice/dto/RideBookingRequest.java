package com.example.bookingservice.dto;

import jakarta.validation.constraints.NotBlank;

public record RideBookingRequest(
        @NotBlank String riderName,
        @NotBlank String pickupLocation,
        @NotBlank String dropoffLocation
) {
}
