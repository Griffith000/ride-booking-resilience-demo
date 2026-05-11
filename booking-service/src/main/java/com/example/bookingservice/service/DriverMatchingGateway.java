package com.example.bookingservice.service;

import com.example.bookingservice.client.DriverMatchingClient;
import com.example.bookingservice.dto.BookingStatus;
import com.example.bookingservice.dto.DriverMatchRequest;
import com.example.bookingservice.dto.DriverMatchResponse;
import com.example.bookingservice.dto.RideBookingRequest;
import com.example.bookingservice.dto.RideBookingResponse;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class DriverMatchingGateway {

    private final DriverMatchingClient driverMatchingClient;

    public DriverMatchingGateway(DriverMatchingClient driverMatchingClient) {
        this.driverMatchingClient = driverMatchingClient;
    }

    @CircuitBreaker(name = "driverService", fallbackMethod = "bookRideCircuitBreakerFallback")
    public RideBookingResponse bookRideThroughDriverService(RideBookingRequest request) {
        DriverMatchResponse driverMatch = driverMatchingClient.matchDriver(
                new DriverMatchRequest(request.riderName(), request.pickupLocation(), request.dropoffLocation())
        );

        return new RideBookingResponse(
                UUID.randomUUID().toString(),
                BookingStatus.BOOKED,
                "Driver matched successfully",
                request.riderName(),
                request.pickupLocation(),
                request.dropoffLocation(),
                driverMatch.driverId(),
                driverMatch.driverName()
        );
    }

    @SuppressWarnings("unused")
    public RideBookingResponse bookRideCircuitBreakerFallback(
            RideBookingRequest request,
            Throwable throwable
    ) {
        BookingStatus status;
        String message;

        if (throwable instanceof CallNotPermittedException) {
            status = BookingStatus.DRIVER_SERVICE_UNAVAILABLE;
            message = "Driver service circuit breaker is open";
        } else if (throwable instanceof FeignException) {
            status = BookingStatus.BOOKING_FAILED;
            message = "Driver service request failed while circuit breaker remained closed";
        } else {
            status = BookingStatus.BOOKING_FAILED;
            message = "Ride booking failed due to an unexpected downstream error";
        }

        return new RideBookingResponse(
                UUID.randomUUID().toString(),
                status,
                message + ": " + throwable.getClass().getSimpleName(),
                request.riderName(),
                request.pickupLocation(),
                request.dropoffLocation(),
                null,
                null
        );
    }
}
