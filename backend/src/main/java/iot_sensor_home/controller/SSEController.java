package iot_sensor_home.controller;

import iot_sensor_home.service.SSEService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
@Slf4j
public class SSEController {
    
    private final SSEService sseService;
    
    @GetMapping(value = "/stream/sensors", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamSensors() {
        log.info("New SSE connection for sensor stream");
        return sseService.createSensorStream();
    }
    
    @GetMapping(value = "/stream/alerts", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamAlerts() {
        log.info("New SSE connection for alert stream");
        return sseService.createAlertStream();
    }
}