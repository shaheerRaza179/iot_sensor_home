package iot_sensor_home.controller;

import iot_sensor_home.service.SSEService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/actuator")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000", "http://frontend:5173"}, allowCredentials = "true")
public class HealthController {
    
    private final SSEService sseService;
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = Map.of(
            "status", "UP",
            "timestamp", System.currentTimeMillis(),
            "connections", Map.of(
                "sensorSSE", sseService.getSensorConnectionCount(),
                "alertSSE", sseService.getAlertConnectionCount()
            ),
            "components", Map.of(
                "database", "UP",
                "kafka", "UP",
                "sse", "UP"
            )
        );
        return ResponseEntity.ok(health);
    }
    
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> info() {
        Map<String, Object> info = Map.of(
            "app", Map.of(
                "name", "IoT Sensor Hub",
                "version", "1.0.0",
                "description", "Real-time IoT sensor monitoring and alerting system"
            ),
            "build", Map.of(
                "time", System.currentTimeMillis(),
                "java", System.getProperty("java.version")
            )
        );
        return ResponseEntity.ok(info);
    }
}