package com.example.mockdriverservice.service;

import com.example.mockdriverservice.dto.DriverControlStateResponse;
import com.example.mockdriverservice.dto.DriverMatchRequest;
import com.example.mockdriverservice.dto.DriverMatchResponse;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MockDriverBehaviorService {

    private final AtomicBoolean failureEnabled = new AtomicBoolean(false);
    private final AtomicBoolean slowEnabled = new AtomicBoolean(false);
    private final AtomicLong requestCounter = new AtomicLong(0);

    public DriverMatchResponse matchDriver(DriverMatchRequest request) {
        long requestNumber = requestCounter.incrementAndGet();

        if (slowEnabled.get()) {
            sleepForThreeSeconds();
        }

        if (failureEnabled.get()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Forced driver service failure");
        }

        if (isIntermittentFailure(requestNumber)) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Built-in intermittent failure");
        }

        return new DriverMatchResponse(
                "DRV-" + requestNumber,
                "Driver-" + requestNumber,
                "2 minutes"
        );
    }

    public DriverControlStateResponse setFailureEnabled(boolean enabled) {
        failureEnabled.set(enabled);
        return state("Forced failure mode updated");
    }

    public DriverControlStateResponse setSlowEnabled(boolean enabled) {
        slowEnabled.set(enabled);
        return state("Slow mode updated");
    }

    public DriverControlStateResponse reset() {
        failureEnabled.set(false);
        slowEnabled.set(false);
        requestCounter.set(0);
        return state("Mock driver service reset");
    }

    public DriverControlStateResponse state(String message) {
        return new DriverControlStateResponse(
                failureEnabled.get(),
                slowEnabled.get(),
                requestCounter.get(),
                message
        );
    }

    private void sleepForThreeSeconds() {
        try {
            Thread.sleep(3000);
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Slow mode interrupted");
        }
    }

    private boolean isIntermittentFailure(long requestNumber) {
        long cyclePosition = requestNumber % 12;
        return cyclePosition == 2 || cyclePosition == 5 || cyclePosition == 8 || cyclePosition == 10;
    }
}
