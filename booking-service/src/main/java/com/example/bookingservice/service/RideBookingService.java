package com.example.bookingservice.service;

import com.example.bookingservice.dto.BookingStatus;
import com.example.bookingservice.dto.RideBookingRequest;
import com.example.bookingservice.dto.RideBookingResponse;
import io.github.resilience4j.bulkhead.BulkheadFullException;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class RideBookingService {

    private final DriverMatchingGateway driverMatchingGateway;

    public RideBookingService(DriverMatchingGateway driverMatchingGateway) {
        this.driverMatchingGateway = driverMatchingGateway;
    }

    @Bulkhead(
            name = "driverServiceBulkhead",
            type = Bulkhead.Type.SEMAPHORE,
            fallbackMethod = "bookRideBulkheadFallback"
    )
    public RideBookingResponse bookRide(RideBookingRequest request) {
        return driverMatchingGateway.bookRideThroughDriverService(request);
    }

    @SuppressWarnings("unused")
    public RideBookingResponse bookRideBulkheadFallback(
            RideBookingRequest request,
            BulkheadFullException exception
    ) {
        return new RideBookingResponse(
                UUID.randomUUID().toString(),
                BookingStatus.CAPACITY_EXCEEDED,
                "Driver matching capacity exceeded: " + exception.getClass().getSimpleName(),
                request.riderName(),
                request.pickupLocation(),
                request.dropoffLocation(),
                null,
                null
        );
    }
}
