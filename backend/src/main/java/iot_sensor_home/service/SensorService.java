package iot_sensor_home.service;

import iot_sensor_home.dto.SensorReadingDto;
import iot_sensor_home.dto.KafkaSensorMessage;
import iot_sensor_home.entity.SensorReading;
import iot_sensor_home.repository.SensorReadingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SensorService {
    
    private final SensorReadingRepository sensorReadingRepository;
    private final AlertService alertService;
    private final SSEService sseService;
    
    public void processSensorReading(KafkaSensorMessage message) {
        log.debug("Processing sensor reading: {}", message);
        
        // Save to database
        SensorReading reading = new SensorReading();
        reading.setSensorId(message.getSensorId());
        reading.setRoom(message.getRoom());
        reading.setType(message.getType());
        reading.setValue(BigDecimal.valueOf(message.getValue()));
        reading.setEventTimestamp(message.getTimestamp());
        
        SensorReading saved = sensorReadingRepository.save(reading);
        
        // Convert to DTO
        SensorReadingDto dto = convertToDto(saved);
        
        // Send real-time update via SSE IMMEDIATELY (before alert processing)
        sseService.sendSensorUpdate(dto);
        
        // Check for anomalies and generate alerts (async to not delay SSE)
        try {
            alertService.checkForAnomalies(dto);
        } catch (Exception e) {
            log.error("Error processing alerts for sensor reading", e);
        }
    }
    
    public List<SensorReadingDto> getLatestReadings() {
        return sensorReadingRepository.findLatestReadingsPerSensor()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<SensorReadingDto> getReadingsByRoom(String room) {
        return sensorReadingRepository.findByRoomOrderByEventTimestampDesc(room)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<SensorReadingDto> getRecentReadings(int hours) {
        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        return sensorReadingRepository.findRecentReadings(since)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    private SensorReadingDto convertToDto(SensorReading reading) {
        SensorReadingDto dto = new SensorReadingDto();
        dto.setId(reading.getSensorId()); // This is the main ID for frontend
        dto.setRoom(reading.getRoom());
        dto.setType(reading.getType());
        
        // Convert value and determine status
        double value = reading.getValue().doubleValue();
        dto.setValue(reading.getType().equals("motion") || reading.getType().equals("smoke") ? 
                    value > 0.5 : value);
        
        dto.setUnit(getUnit(reading.getType()));
        dto.setStatus(determineStatus(reading.getType(), value));
        // Convert LocalDateTime to Instant using system default zone for proper UTC handling
        dto.setLastUpdated(reading.getEventTimestamp().atZone(java.time.ZoneId.systemDefault()).toInstant());
        
        log.debug("Converted sensor reading to DTO: {}", dto);
        return dto;
    }
    
    private String getUnit(String type) {
        return switch (type) {
            case "temperature" -> "°C";
            case "humidity" -> "%";
            case "gas" -> "ppm";
            case "power" -> "W";
            default -> "";
        };
    }
    
    private String determineStatus(String type, double value) {
        return switch (type) {
            case "temperature" -> value > 30 ? "critical" : value > 27 ? "warning" : "normal";
            case "humidity" -> value > 70 ? "critical" : value > 60 ? "warning" : "normal";
            case "gas" -> value > 400 ? "critical" : value > 300 ? "warning" : "normal";
            case "power" -> value > 1800 ? "critical" : value > 1500 ? "warning" : "normal";
            case "smoke" -> value > 0.5 ? "critical" : "normal";
            default -> "normal";
        };
    }
    
    public void submitManualReading(String sensorId, String room, String type, Double value) {
        log.info("Manual sensor reading submitted: {} = {} in {} (sensorId: {})", type, value, room, sensorId);
        
        // Save to database
        SensorReading reading = new SensorReading();
        reading.setSensorId(sensorId);
        reading.setRoom(room);
        reading.setType(type);
        reading.setValue(BigDecimal.valueOf(value));
        // Use UTC-aware timestamp for consistency
        reading.setEventTimestamp(java.time.LocalDateTime.now(java.time.ZoneOffset.UTC));
        
        SensorReading saved = sensorReadingRepository.save(reading);
        log.info("Sensor reading saved to database with ID: {}", saved.getId());
        
        // Convert to DTO
        SensorReadingDto dto = convertToDto(saved);
        log.info("Converted to DTO: {}", dto);
        
        // Send real-time update via SSE IMMEDIATELY (before alert processing)
        log.info("Sending IMMEDIATE SSE update for sensor: {}", dto.getId());
        sseService.sendSensorUpdate(dto);
        
        // Check for anomalies and generate alerts (async to not delay SSE)
        try {
            alertService.checkForAnomalies(dto);
        } catch (Exception e) {
            log.error("Error processing alerts for sensor reading", e);
        }
        
        log.info("Manual sensor reading processing completed");
    }
    
    public void simulateAnomalousReading(String room, String type) {
        log.info("Simulating anomalous reading: {} in {}", type, room);
        
        double anomalousValue = switch (type) {
            case "temperature" -> 35.0 + Math.random() * 5; // 35-40°C
            case "humidity" -> 85.0 + Math.random() * 10; // 85-95%
            case "gas" -> 500.0 + Math.random() * 200; // 500-700ppm
            case "power" -> 2000.0 + Math.random() * 500; // 2000-2500W
            case "smoke" -> 1.0; // Smoke detected
            case "motion" -> 1.0; // Motion detected
            default -> 100.0;
        };
        
        submitManualReading(room + "-" + type, room, type, anomalousValue);
    }
}