package com.example.bookingservice.controller;

import com.example.bookingservice.dto.RideBookingRequest;
import com.example.bookingservice.dto.RideBookingResponse;
import com.example.bookingservice.service.RideBookingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rides")
public class RideBookingController {

    private final RideBookingService rideBookingService;

    public RideBookingController(RideBookingService rideBookingService) {
        this.rideBookingService = rideBookingService;
    }

    @PostMapping("/book")
    public RideBookingResponse bookRide(@Valid @RequestBody RideBookingRequest request) {
        return rideBookingService.bookRide(request);
    }
}
