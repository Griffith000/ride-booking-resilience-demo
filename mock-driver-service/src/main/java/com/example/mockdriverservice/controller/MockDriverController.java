package com.example.mockdriverservice.controller;

import com.example.mockdriverservice.dto.DriverControlStateResponse;
import com.example.mockdriverservice.dto.DriverMatchRequest;
import com.example.mockdriverservice.dto.DriverMatchResponse;
import com.example.mockdriverservice.service.MockDriverBehaviorService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/mock/driver")
public class MockDriverController {

    private final MockDriverBehaviorService mockDriverBehaviorService;

    public MockDriverController(MockDriverBehaviorService mockDriverBehaviorService) {
        this.mockDriverBehaviorService = mockDriverBehaviorService;
    }

    @PostMapping("/match")
    public DriverMatchResponse matchDriver(@RequestBody DriverMatchRequest request) {
        return mockDriverBehaviorService.matchDriver(request);
    }

    @PostMapping("/control/failure")
    public DriverControlStateResponse setFailure(@RequestParam boolean enabled) {
        return mockDriverBehaviorService.setFailureEnabled(enabled);
    }

    @PostMapping("/control/slow")
    public DriverControlStateResponse setSlow(@RequestParam boolean enabled) {
        return mockDriverBehaviorService.setSlowEnabled(enabled);
    }

    @DeleteMapping("/control/reset")
    public DriverControlStateResponse reset() {
        return mockDriverBehaviorService.reset();
    }

    @GetMapping("/control/state")
    public DriverControlStateResponse state() {
        return mockDriverBehaviorService.state("Current mock driver state");
    }
}
