package com.iot.home.readings.controller;

import com.iot.home.readings.dto.SensorReadingResponse;
import com.iot.home.readings.service.SensorReadingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("/api/sensors")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SensorReadingController {
    
    private final SensorReadingService sensorReadingService;
    
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<SensorReadingResponse> streamSensorReadings() {
        return sensorReadingService.streamReadings();
    }
    
    @GetMapping("/latest")
    public List<SensorReadingResponse> getLatestReadings() {
        return sensorReadingService.getLatestReadings();
    }
    
    @GetMapping("/room/{room}")
    public List<SensorReadingResponse> getReadingsByRoom(@PathVariable String room) {
        return sensorReadingService.getReadingsByRoom(room);
    }
}
