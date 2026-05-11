package com.example.bookingservice.client;

import com.example.bookingservice.dto.DriverMatchRequest;
import com.example.bookingservice.dto.DriverMatchResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "driver-service", url = "${driver-service.url}")
public interface DriverMatchingClient {

    @PostMapping("/mock/driver/match")
    DriverMatchResponse matchDriver(@RequestBody DriverMatchRequest request);
}
