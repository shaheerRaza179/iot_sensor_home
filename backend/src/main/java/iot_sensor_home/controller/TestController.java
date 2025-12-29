package iot_sensor_home.controller;

import iot_sensor_home.dto.KafkaSensorMessage;
import iot_sensor_home.dto.SensorReadingDto;
import iot_sensor_home.service.KafkaProducerService;
import iot_sensor_home.service.SSEService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
@Slf4j
public class TestController {
    
    private final KafkaProducerService kafkaProducerService;
    private final SSEService sseService;
    
    @PostMapping("/sensor")
    public ResponseEntity<Map<String, String>> testSensor() {
        try {
            // Send test sensor reading
            KafkaSensorMessage testReading = new KafkaSensorMessage(
                "Test-temperature",
                "Kitchen",
                "temperature",
                25.5,
                LocalDateTime.now()
            );
            
            kafkaProducerService.sendSensorReading(testReading);
            log.info("Test sensor reading sent: {}", testReading);
            
            return ResponseEntity.ok(Map.of("status", "success", "message", "Test sensor reading sent"));
        } catch (Exception e) {
            log.error("Error sending test sensor reading", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/sse")
    public ResponseEntity<Map<String, String>> testSSE() {
        try {
            // Send test data directly via SSE
            SensorReadingDto testReading = new SensorReadingDto(
                "Test-SSE-temperature",
                "Kitchen",
                "temperature",
                26.7,
                "°C",
                "normal",
                java.time.Instant.now()
            );
            
            sseService.sendSensorUpdate(testReading);
            log.info("Test SSE sensor reading sent: {}", testReading);
            
            return ResponseEntity.ok(Map.of(
                "status", "success", 
                "message", "Test SSE reading sent",
                "connections", String.valueOf(sseService.getSensorConnectionCount())
            ));
        } catch (Exception e) {
            log.error("Error sending test SSE reading", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/high-temp")
    public ResponseEntity<Map<String, String>> testHighTemp() {
        try {
            // Send high temperature to trigger alert
            KafkaSensorMessage highTemp = new KafkaSensorMessage(
                "Kitchen-temperature",
                "Kitchen",
                "temperature",
                35.0, // High temperature
                LocalDateTime.now()
            );
            
            kafkaProducerService.sendSensorReading(highTemp);
            log.info("High temperature test sent: {}", highTemp);
            
            return ResponseEntity.ok(Map.of("status", "success", "message", "High temperature test sent"));
        } catch (Exception e) {
            log.error("Error sending high temperature test", e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}