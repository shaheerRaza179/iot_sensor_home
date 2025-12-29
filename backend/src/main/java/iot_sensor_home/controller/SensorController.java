package iot_sensor_home.controller;

import iot_sensor_home.dto.SensorReadingDto;
import iot_sensor_home.service.SensorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/sensors")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
@Slf4j
public class SensorController {
    
    private final SensorService sensorService;
    
    @GetMapping("/latest")
    public ResponseEntity<List<SensorReadingDto>> getLatestReadings() {
        try {
            List<SensorReadingDto> readings = sensorService.getLatestReadings();
            return ResponseEntity.ok(readings);
        } catch (Exception e) {
            log.error("Error fetching latest readings", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/room/{room}")
    public ResponseEntity<List<SensorReadingDto>> getReadingsByRoom(@PathVariable String room) {
        try {
            List<SensorReadingDto> readings = sensorService.getReadingsByRoom(room);
            return ResponseEntity.ok(readings);
        } catch (Exception e) {
            log.error("Error fetching readings for room: {}", room, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/recent")
    public ResponseEntity<List<SensorReadingDto>> getRecentReadings(
            @RequestParam(defaultValue = "24") int hours) {
        try {
            List<SensorReadingDto> readings = sensorService.getRecentReadings(hours);
            return ResponseEntity.ok(readings);
        } catch (Exception e) {
            log.error("Error fetching recent readings for {} hours", hours, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/trends")
    public ResponseEntity<Map<String, Object>> getTrendData(
            @RequestParam(defaultValue = "24") int hours,
            @RequestParam(defaultValue = "temperature") String type) {
        try {
            List<SensorReadingDto> readings = sensorService.getRecentReadings(hours);
            
            // Filter by sensor type and group by room
            Map<String, List<SensorReadingDto>> roomData = readings.stream()
                .filter(reading -> type.equals(reading.getType()))
                .collect(Collectors.groupingBy(SensorReadingDto::getRoom));
            
            // Convert to trend format
            Map<String, Object> trendData = Map.of(
                "type", type,
                "hours", hours,
                "data", roomData,
                "totalReadings", readings.size()
            );
            
            return ResponseEntity.ok(trendData);
        } catch (Exception e) {
            log.error("Error fetching trend data for type: {} and hours: {}", type, hours, e);
            return ResponseEntity.internalServerError().build();
        }
    }
}